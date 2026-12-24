
package dragonshoard.core.expression;

import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.IVariableNode;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.api.NodeTypes;
import dragonshoard.core.expression.node.func.NodeFuncDoubleToObject;
import dragonshoard.core.expression.node.func.NodeFuncLongToObject;
import dragonshoard.core.expression.node.func.NodeFuncObjectLongLongToLong;
import dragonshoard.core.expression.node.func.NodeFuncObjectLongToLong;
import dragonshoard.core.expression.node.func.NodeFuncObjectObjectToObject;
import dragonshoard.core.expression.node.func.NodeFuncObjectToBoolean;
import dragonshoard.core.expression.node.func.NodeFuncObjectToLong;
import dragonshoard.core.expression.node.func.NodeFuncObjectToObject;
import dragonshoard.core.expression.node.func.NodeFuncToBoolean;
import dragonshoard.core.expression.node.func.NodeFuncToDouble;
import dragonshoard.core.expression.node.func.NodeFuncToLong;
import dragonshoard.core.expression.node.func.NodeFuncToObject;
import dragonshoard.core.expression.node.value.NodeConstantBoolean;
import dragonshoard.core.expression.node.value.NodeConstantDouble;
import dragonshoard.core.expression.node.value.NodeConstantLong;
import dragonshoard.core.expression.node.value.NodeConstantObject;
import dragonshoard.core.expression.node.value.NodeVariableBoolean;
import dragonshoard.core.expression.node.value.NodeVariableDouble;
import dragonshoard.core.expression.node.value.NodeVariableLong;
import dragonshoard.core.expression.node.value.NodeVariableObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public class FunctionContext extends FunctionContextBase {

    public static final String FUNCTION_ARG_SEPARATOR = "@";

    public final String name;

    private final FunctionContext[] parents;
    private final Map<String, IExpressionNode> variables = new HashMap<>();
    private final Map<String, Map<List<Class<?>>, INodeFunc>> functions = new HashMap<>();

    @Deprecated
    public FunctionContext() {
        this("");
    }

    @Deprecated
    public FunctionContext(FunctionContext parent) {
        this("", parent);
    }

    @Deprecated
    public FunctionContext(FunctionContext... parents) {
        this("", parents);
    }

    public FunctionContext(String name) {
        this.name = name;
        this.parents = new FunctionContext[0];
    }

    public FunctionContext(String name, FunctionContext parent) {
        this.name = name;
        this.parents = new FunctionContext[] { parent };
    }

    public FunctionContext(String name, FunctionContext... parents) {
        this.name = name;
        this.parents = parents.clone();
    }

    public FunctionContext[] getParents() {
        return this.parents;
    }

    public IExpressionNode getVariable(String name) {
        name = name.toLowerCase(Locale.ROOT);

        IExpressionNode current = this.variables.get(name);
        if (current != null) {
            return current;
        }

        for (FunctionContext parent : this.parents) {
            IExpressionNode node = parent.getVariable(name);
            if (node != null) {
                return node;
            }
        }

        INodeFunc function = getFunction(name, Collections.emptyList());
        if (function != null) {
            try {
                return function.getNode(new NodeStack());
            } catch (InvalidExpressionException exception) {
                throw new IllegalStateException(
                    "Found a 0-args function that didn't allow us to get a node for it!",
                    exception
                );
            }
        }

        return null;
    }

    public boolean hasLocalVariable(String name) {
        name = name.toLowerCase(Locale.ROOT);
        return this.variables.containsKey(name);
    }

    public <E extends IExpressionNode> E putVariable(String name, E node) {
        name = name.toLowerCase(Locale.ROOT);

        if (NodeTypes.getType(name) != null) {
            throw new IllegalArgumentException(
                "Cannot add a variable that clashes with a type! (Name = '" +
                name + "', Types = " + NodeTypes.getValidTypeNames() + ")"
            );
        }

        this.variables.put(name, node);
        return node;
    }

    public IVariableNode putVariable(String name, Class<?> type) {
        if (type == boolean.class) {
            return putVariableBoolean(name);
        }

        if (type == long.class) {
            return putVariableLong(name);
        }

        if (type == double.class) {
            return putVariableDouble(name);
        }

        return putVariableObject(name, type);
    }

    public NodeVariableLong putVariableLong(String name) {
        NodeVariableLong node = new NodeVariableLong(name);
        return putVariable(name, node);
    }

    public NodeVariableDouble putVariableDouble(String name) {
        NodeVariableDouble node = new NodeVariableDouble(name);
        return putVariable(name, node);
    }

    public NodeVariableBoolean putVariableBoolean(String name) {
        NodeVariableBoolean node = new NodeVariableBoolean(name);
        return putVariable(name, node);
    }

    public NodeVariableObject<String> putVariableString(String name) {
        return putVariableObject(name, String.class);
    }

    public <T> NodeVariableObject<T> putVariableObject(String name, Class<T> type) {
        NodeVariableObject<T> node = new NodeVariableObject<>(name, type);
        return putVariable(name, node);
    }

    public void putConstantLong(final String name, final long value) {
        putVariable(name, new IExpressionNode.INodeLong() {

            @Override
            public String toString() {
                return name + " = " + value + "L";
            }

            @Override
            public long evaluate() {
                return value;
            }

            @Override
            public IExpressionNode.INodeLong inline() {
                return new NodeConstantLong(value);
            }
        });
    }

    public void putConstantDouble(final String name, final double value) {
        putVariable(name, new IExpressionNode.INodeDouble() {

            @Override
            public String toString() {
                return name + " = " + value + "D";
            }

            @Override
            public double evaluate() {
                return value;
            }

            @Override
            public IExpressionNode.INodeDouble inline() {
                return new NodeConstantDouble(value);
            }
        });
    }

    public void putConstantBoolean(final String name, final boolean value) {
        putVariable(name, new IExpressionNode.INodeBoolean() {

            @Override
            public boolean evaluate() {
                return value;
            }

            @Override
            public IExpressionNode.INodeBoolean inline() {
                return NodeConstantBoolean.of(value);
            }

            @Override
            public String toString() {
                return name + " = " + value;
            }
        });
    }

    public <T> void putConstant(final String name, final Class<T> type, final T value) {
        putVariable(name, new IExpressionNode.INodeObject<T>() {

            @Override
            public T evaluate() {
                return value;
            }

            @Override
            public Class<T> getType() {
                return type;
            }

            @Override
            public IExpressionNode.INodeObject<T> inline() {
                return new NodeConstantObject<>(type, value);
            }

            @Override
            public String toString() {
                return name + " = " + value;
            }
        });
    }

    public void putParsedConstant(String name, String value) {
        if (InternalCompiler.isValidLong(value)) {
            putConstantLong(name, InternalCompiler.parseValidLong(value));
        } else if (InternalCompiler.isValidDouble(value)) {
            putConstantDouble(name, Double.parseDouble(value));
        } else if ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) {
            putConstantBoolean(name, "true".equalsIgnoreCase(value));
        } else {
            putConstant(name, String.class, value);
        }
    }

    public Set<String> getAllVariables() {
        return this.variables.keySet();
    }

    public INodeFunc getFunction(String name, List<Class<?>> args) {
        Map<List<Class<?>>, INodeFunc> map = this.functions.get(name);

        if (map != null) {
            INodeFunc function = map.get(args);
            if (function != null) {
                return function;
            }
        }

        for (FunctionContext parent : this.parents) {
            INodeFunc function = parent.getFunction(name, args);
            if (function != null) {
                return function;
            }
        }

        return null;
    }

    public Map<List<Class<?>>, INodeFunc> getFunctions(String name) {
        name = name.toLowerCase(Locale.ROOT);

        Map<List<Class<?>>, INodeFunc> map = new HashMap<>();
        getFunctions0(name, map);

        return map;
    }

    public Map<String, Map<List<Class<?>>, INodeFunc>> getAllFunctions() {
        return this.functions;
    }

    private void getFunctions0(String name, Map<List<Class<?>>, INodeFunc> map) {
        for (FunctionContext parent : this.parents) {
            parent.getFunctions0(name, map);
        }

        Map<List<Class<?>>, INodeFunc> all = this.functions.get(name);
        if (all != null) {
            map.putAll(all);
        }
    }

    private static List<Class<?>> getArgTypes(INodeFunc function) {
        NodeStackRecording recorder = new NodeStackRecording();

        try {
            function.getNode(recorder);
        } catch (InvalidExpressionException exception) {
            throw new IllegalStateException("This should never happen!", exception);
        }

        List<Class<?>> types = new ArrayList<>(recorder.types);
        Collections.reverse(types);

        return types;
    }

    public <F extends INodeFunc> F putFunction(String name, F function) {
        name = name.toLowerCase(Locale.ROOT);

        Map<List<Class<?>>, INodeFunc> map =
            this.functions.computeIfAbsent(name, key -> new HashMap<>());

        map.put(getArgTypes(function), function);
        return function;
    }

    public INodeFunc.INodeFuncLong put_l(
        String name,
        NodeFuncToLong.IFuncToLong function
    ) {
        return (INodeFunc.INodeFuncLong) putFunction(
            name,
            new NodeFuncToLong(name, function)
        );
    }

    public INodeFunc.INodeFuncDouble put_d(
        String name,
        NodeFuncToDouble.IFuncToDouble function
    ) {
        return (INodeFunc.INodeFuncDouble) putFunction(
            name,
            new NodeFuncToDouble(name, function)
        );
    }

    public INodeFunc.INodeFuncBoolean put_b(
        String name,
        NodeFuncToBoolean.IFuncToBoolean function
    ) {
        return (INodeFunc.INodeFuncBoolean) putFunction(
            name,
            new NodeFuncToBoolean(name, function)
        );
    }

    public INodeFunc.INodeFuncObject<String> put_s(
        String name,
        Supplier<String> function
    ) {
        return put_o(name, String.class, function);
    }

    public <T> INodeFunc.INodeFuncObject<T> put_o(
        String name,
        Class<T> type,
        Supplier<T> function
    ) {
        return (INodeFunc.INodeFuncObject<T>) putFunction(
            name,
            new NodeFuncToObject<>(name, type, function)
        );
    }

    public INodeFunc.INodeFuncObject<String> put_l_s(
        String name,
        NodeFuncLongToObject.IFuncLongToObject<String> function
    ) {
        return (INodeFunc.INodeFuncObject<String>) put_l_o(
            name,
            String.class,
            function
        );
    }

    public INodeFunc.INodeFuncObject<String> put_d_s(
        String name,
        NodeFuncDoubleToObject.IFuncDoubleToObject<String> function
    ) {
        return (INodeFunc.INodeFuncObject<String>) put_d_o(
            name,
            String.class,
            function
        );
    }

    public INodeFunc.INodeFuncBoolean put_s_b(
        String name,
        NodeFuncObjectToBoolean.IFuncObjectToBoolean<String> function
    ) {
        return (INodeFunc.INodeFuncBoolean) put_o_b(
            name,
            String.class,
            function
        );
    }

    public INodeFunc.INodeFuncLong put_s_l(
        String name,
        NodeFuncObjectToLong.IFuncObjectToLong<String> function
    ) {
        return (INodeFunc.INodeFuncLong) put_o_l(
            name,
            String.class,
            function
        );
    }

    public INodeFunc.INodeFuncLong put_sl_l(
        String name,
        NodeFuncObjectLongToLong.IFuncObjectLongToLong<String> function
    ) {
        return (INodeFunc.INodeFuncLong) put_ol_l(
            name,
            String.class,
            function
        );
    }

    public INodeFunc.INodeFuncLong put_sl_l(
        String name,
        NodeFuncObjectLongLongToLong.IFuncObjectLongLongToLong<String> function
    ) {
        return (INodeFunc.INodeFuncLong) put_oll_l(
            name,
            String.class,
            function
        );
    }

    public <A> INodeFunc.INodeFuncObject<String> put_o_s(
        String name,
        Class<A> argA,
        NodeFuncObjectToObject.IFuncObjectToObject<A, String> function
    ) {
        return (INodeFunc.INodeFuncObject<String>) put_o_o(
            name,
            argA,
            String.class,
            function
        );
    }

    public INodeFunc.INodeFuncObject<String> put_s_s(
        String name,
        NodeFuncObjectToObject.IFuncObjectToObject<String, String> function
    ) {
        return (INodeFunc.INodeFuncObject<String>) put_o_o(
            name,
            String.class,
            String.class,
            function
        );
    }

    public INodeFunc.INodeFuncObject<String> put_ss_s(
        String name,
        NodeFuncObjectObjectToObject.IFuncObjectObjectToObject<String, String, String> function
    ) {
        return (INodeFunc.INodeFuncObject<String>) put_oo_o(
            name,
            String.class,
            String.class,
            String.class,
            function
        );
    }
}
