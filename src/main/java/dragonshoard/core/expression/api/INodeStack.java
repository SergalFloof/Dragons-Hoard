package dragonshoard.core.expression.api;

public interface INodeStack {
    IExpressionNode.INodeLong popLong() throws InvalidExpressionException;

    IExpressionNode.INodeDouble popDouble() throws InvalidExpressionException;

    IExpressionNode.INodeBoolean popBoolean() throws InvalidExpressionException;

    <T> IExpressionNode.INodeObject<T> popObject(Class<T> type) throws InvalidExpressionException;

    default IExpressionNode pop(Class<?> type) throws InvalidExpressionException {
        if (type == long.class) {
            return popLong();
        }
        if (type == double.class) {
            return popDouble();
        }
        if (type == boolean.class) {
            return popBoolean();
        }
        return popObject(type);
    }
}
