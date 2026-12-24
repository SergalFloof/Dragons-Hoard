package dragonshoard.core.expression.api;

public interface INodeFunc {
    IExpressionNode getNode(INodeStack stack) throws InvalidExpressionException;

    interface INodeFuncLong extends INodeFunc {
        @Override
        IExpressionNode.INodeLong getNode(INodeStack stack) throws InvalidExpressionException;
    }

    interface INodeFuncDouble extends INodeFunc {
        @Override
        IExpressionNode.INodeDouble getNode(INodeStack stack) throws InvalidExpressionException;
    }

    interface INodeFuncBoolean extends INodeFunc {
        @Override
        IExpressionNode.INodeBoolean getNode(INodeStack stack) throws InvalidExpressionException;
    }

    interface INodeFuncObject<T> extends INodeFunc {
        @Override
        IExpressionNode.INodeObject<T> getNode(INodeStack stack) throws InvalidExpressionException;

        Class<T> getType();
    }
}
