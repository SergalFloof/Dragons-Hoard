package dragonshoard.core.json;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.expression.InternalCompiler;
import dragonshoard.core.expression.api.IConstantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.api.NodeTypes;
import dragonshoard.core.expression.node.value.ITickableNode;
import dragonshoard.core.expression.node.value.NodeStateful;
import dragonshoard.core.expression.node.value.NodeStateful.IGetterFunc;
import dragonshoard.core.expression.node.value.NodeUpdatable;

public class JsonVariableObject {

    public Map<String, ITickableNode.Source> variables = new LinkedHashMap<>();

    private ITickableNode.Source[] variablesArray;

    protected void putVariables(JsonObject values, FunctionContext fnCtx) {
        for (Entry<String, JsonElement> entry : values.entrySet()) {
            String name = entry.getKey().toLowerCase(Locale.ROOT);

            if (fnCtx.hasLocalVariable(name)) {
                throw new JsonSyntaxException("Duplicate local variable '" + name + "'");
            } else if (fnCtx.getVariable(name) != null) {
                // Allow overriding of higher up variables.
                continue;
            }

            JsonElement value = entry.getValue();
            String type = null;
            String getter = null;
            String rounder = null;

            if (value.isJsonObject()) {
                JsonObject objValue = value.getAsJsonObject();
                value = objValue.get("value");

                type = getOptionalString(objValue, "type");
                getter = getOptionalString(objValue, "getter");
                rounder = getOptionalString(objValue, "rounder");
            }

            if (value == null || !value.isJsonPrimitive()) {
                throw new JsonSyntaxException(
                    "Expected a primitive, got " + value +
                    " for the variable '" + name + "'"
                );
            }

            NodeStateful stateful = null;
            FunctionContext fnCtxValue = new FunctionContext("Value Object", fnCtx);

            if (getter != null) {
                Class<?> nodeType;

                try {
                    nodeType = NodeTypes.parseType(type);
                } catch (InvalidExpressionException exception) {
                    throw new JsonSyntaxException(
                        "Could not parse node type for variable '" + name + "'",
                        exception
                    );
                }

                IGetterFunc getterFunc = parseGetterFunction(getter, fnCtx);

                try {
                    stateful = new NodeStateful(name, nodeType, getterFunc);
                } catch (InvalidExpressionException exception) {
                    throw new JsonSyntaxException(
                        "Could not create a getter for the variable '" + name + "'",
                        exception
                    );
                }

                fnCtx.putVariable(name, stateful.getter);
                fnCtxValue.putVariable(name, stateful.variable);

                if (rounder != null) {
                    FunctionContext fnCtx2 = new FunctionContext("Rounding", fnCtx);
                    fnCtx2.putVariable("last", stateful.last);
                    fnCtx2.putVariable("current", stateful.variable);
                    fnCtx2.putVariable("value", stateful.rounderValue);

                    try {
                        IExpressionNode nodeRounder =
                            InternalCompiler.compileExpression(rounder, fnCtx2);
                        stateful.setRounder(nodeRounder);
                    } catch (InvalidExpressionException exception) {
                        throw new JsonSyntaxException(
                            "Could not compile a rounder for the variable '" + name + "'",
                            exception
                        );
                    }
                }
            }

            String expression = value.getAsString();
            IExpressionNode node;

            try {
                node = InternalCompiler.compileExpression(expression, fnCtxValue);
            } catch (InvalidExpressionException exception) {
                throw new JsonSyntaxException(
                    "Failed to compile variable " + name,
                    exception
                );
            }

            if (node instanceof IConstantNode) {
                // No point in adding it to variables.
                fnCtx.putVariable(name, node);
                continue;
            }

            if (variables.containsKey(name)) {
                ITickableNode.Source existing = variables.get(name);
                existing.setSource(node);
            } else if (stateful != null) {
                stateful.setSource(node);
                variables.put(name, stateful);
            } else {
                NodeUpdatable nodeUpdatable = new NodeUpdatable(name, node);
                variables.put(name, nodeUpdatable);
                fnCtx.putVariable(name, nodeUpdatable.variable);
            }
        }
    }

    private static String getOptionalString(JsonObject object, String key) {
        JsonElement element = object.get(key);
        return element == null || element.isJsonNull()
            ? null
            : element.getAsString();
    }

    private static IGetterFunc parseGetterFunction(String getter, FunctionContext fnCtx) {
        if ("interpolate_partial_ticks".equalsIgnoreCase(getter)) {
            return NodeStateful.GetterType.INTERPOLATE_PARTIAL_TICKS;
        }

        if ("last".equalsIgnoreCase(getter)) {
            return NodeStateful.GetterType.USE_LAST;
        }

        if ("var".equalsIgnoreCase(getter)) {
            return NodeStateful.GetterType.USE_VAR;
        }

        return (var, last) -> {
            FunctionContext fnCtx2 = new FunctionContext("Getters", fnCtx);
            fnCtx2.putVariable("var", var);
            fnCtx2.putVariable("last", last);
            return InternalCompiler.compileExpression(getter, fnCtx2);
        };
    }

    protected void finaliseVariables() {
        variablesArray = variables.values().toArray(new ITickableNode.Source[0]);
    }

    public ITickableNode[] createTickableNodes() {
        ITickableNode[] nodes = new ITickableNode[variablesArray.length];

        for (int i = 0; i < nodes.length; i++) {
            nodes[i] = variablesArray[i].createTickable();
        }

        return nodes;
    }
}