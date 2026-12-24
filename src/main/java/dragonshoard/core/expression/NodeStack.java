package dragonshoard.core.expression;

import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.node.cast.NodeCasting;
import java.util.ArrayList;
import java.util.List;

public class NodeStack implements INodeStack {
    private final List<IExpressionNode> stack = new ArrayList<>();

    private INodeFunc currentlyPopping;
    private List<Class<?>> recordingTypes;
    private int index;

    public NodeStack() {
    }

    public NodeStack(IExpressionNode... nodes) {
        for (IExpressionNode node : nodes) {
            push(node);
        }
    }

    public <T extends IExpressionNode> T push(T node) {
        stack.add(node);
        ExpressionDebugManager.debugPrintln("Pushed " + node);
        return node;
    }

    public IExpressionNode pop() throws InvalidExpressionException {
        if (stack.isEmpty()) {
            throw new InvalidExpressionException("No more nodes to pop!");
        }
        IExpressionNode node = stack.remove(stack.size() - 1);
        ExpressionDebugManager.debugPrintln("Popped " + node);
        return node;
    }

    public IExpressionNode peek() throws InvalidExpressionException {
        if (stack.isEmpty()) {
            throw new InvalidExpressionException("No more nodes to peek!");
        }
        return stack.get(stack.size() - 1);
    }

    public List<IExpressionNode> peek(int count) throws InvalidExpressionException {
        if (stack.size() < count) {
            throw new InvalidExpressionException("Not enough nodes to peek!");
        }
        List<IExpressionNode> nodes = new ArrayList<>(count);
        int stackIndex = stack.size() - 1;
        for (int i = count; i > 0; i--) {
            nodes.add(stack.get(stackIndex--));
        }
        return nodes;
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }

    public void setRecorder(List<Class<?>> expected, INodeFunc toTest) throws InvalidExpressionException {
        checkAndRemoveRecorder();
        ExpressionDebugManager.debugStart("Recording " + toTest + ", expecting " + expected);
        recordingTypes = new ArrayList<>(expected);
        currentlyPopping = toTest;
        index = 0;
    }

    public void checkAndRemoveRecorder() throws InvalidExpressionException {
        if (recordingTypes == null) {
            return;
        }
        if (index != recordingTypes.size()) {
            throw new InvalidExpressionException(
                    "Only removed " + recordingTypes.subList(0, index) + ", expected to remove "
                            + recordingTypes + " for " + currentlyPopping);
        }

        ExpressionDebugManager.debugEnd("Record was correct");
        recordingTypes = null;
        currentlyPopping = null;
        index = 0;
    }

    private void checkTypeMatch(Class<?> type) throws InvalidExpressionException {
        if (recordingTypes == null) {
            return;
        }
        if (index >= recordingTypes.size()) {
            throw new InvalidExpressionException(
                    "Attempted to pop off " + type + ", but the function was not allowed to!");
        }

        Class<?> said = recordingTypes.get(index);
        if (said != type) {
            throw new InvalidExpressionException(
                    "Attempted to pop off " + type + ", but the function previously popped off !");
        }
        index++;
    }

    @Override
    public String toString() {
        return stack.toString();
    }

    public IExpressionNode.INodeLong popLong() throws InvalidExpressionException {
        checkTypeMatch(long.class);
        IExpressionNode node = pop();
        if (node instanceof IExpressionNode.INodeLong) {
            return (IExpressionNode.INodeLong) node;
        }
        throw new InvalidExpressionException("Cannot cast " + node + " to a long!");
    }

    public IExpressionNode.INodeDouble popDouble() throws InvalidExpressionException {
        checkTypeMatch(double.class);
        return NodeCasting.castToDouble(pop());
    }

    public IExpressionNode.INodeBoolean popBoolean() throws InvalidExpressionException {
        checkTypeMatch(boolean.class);
        IExpressionNode node = pop();
        if (node instanceof IExpressionNode.INodeBoolean) {
            return (IExpressionNode.INodeBoolean) node;
        }
        throw new InvalidExpressionException("Cannot cast " + node + " to a boolean!");
    }

    @SuppressWarnings("unchecked")
    public <T> IExpressionNode.INodeObject<T> popObject(Class<T> type) throws InvalidExpressionException {
        checkTypeMatch(type);
        IExpressionNode node = pop();
        if (node instanceof IExpressionNode.INodeObject) {
            IExpressionNode.INodeObject<?> objectNode = (IExpressionNode.INodeObject<?>) node;
            if (objectNode.getType() == type) {
                return (IExpressionNode.INodeObject<T>) objectNode;
            }
            throw new InvalidExpressionException(
                    "Cannot cast " + objectNode.getType().getSimpleName() + " to " + type.getSimpleName() + "!");
        }

        throw new InvalidExpressionException("Cannot cast " + node + " to " + type.getSimpleName() + "!");
    }
}
