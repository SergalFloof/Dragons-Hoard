package dragonshoard.core.expression;

import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.api.NodeType;
import dragonshoard.core.expression.api.NodeTypes;
import dragonshoard.core.expression.node.value.NodeConstantBoolean;
import dragonshoard.core.expression.node.value.NodeConstantDouble;
import dragonshoard.core.expression.node.value.NodeConstantLong;
import dragonshoard.core.expression.node.value.NodeConstantObject;
import java.util.ArrayList;
import java.util.List;

public class NodeStackRecording implements INodeStack {
    public final List<Class<?>> types = new ArrayList<>();

    public Class<?>[] toArray() {
        return types.toArray(new Class<?>[0]);
    }

    public IExpressionNode.INodeLong popLong() throws InvalidExpressionException {
        types.add(long.class);
        return NodeConstantLong.ZERO;
    }

    public IExpressionNode.INodeDouble popDouble() throws InvalidExpressionException {
        types.add(double.class);
        return NodeConstantDouble.ZERO;
    }

    public IExpressionNode.INodeBoolean popBoolean() throws InvalidExpressionException {
        types.add(boolean.class);
        return NodeConstantBoolean.FALSE;
    }

    @SuppressWarnings("unchecked")
    public <T> IExpressionNode.INodeObject<T> popObject(Class<T> type) throws InvalidExpressionException {
        types.add(type);
        NodeType<T> nodeType = NodeTypes.getType(type);
        if (nodeType == null) {
            throw new IllegalStateException("Unknown " + type);
        }
        return (IExpressionNode.INodeObject<T>) new NodeConstantObject<>(type, nodeType.defaultValue);
    }
}
