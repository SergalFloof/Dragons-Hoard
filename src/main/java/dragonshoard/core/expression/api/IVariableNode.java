package dragonshoard.core.expression.api;

public interface IVariableNode extends IExpressionNode {
    void set(IExpressionNode node);

    void setConstant(boolean constant);

    boolean isConstant();

    interface IVariableNodeLong extends IVariableNode, IExpressionNode.INodeLong {
        void set(long value);

        @Override
        default void set(IExpressionNode node) {
            set(((IExpressionNode.INodeLong) node).evaluate());
        }
    }

    interface IVariableNodeDouble extends IVariableNode, IExpressionNode.INodeDouble {
        void set(double value);

        @Override
        default void set(IExpressionNode node) {
            set(((IExpressionNode.INodeDouble) node).evaluate());
        }
    }

    interface IVariableNodeBoolean extends IVariableNode, IExpressionNode.INodeBoolean {
        void set(boolean value);

        @Override
        default void set(IExpressionNode node) {
            set(((IExpressionNode.INodeBoolean) node).evaluate());
        }
    }

    interface IVariableNodeObject<T> extends IVariableNode, IExpressionNode.INodeObject<T> {
        void set(T value);

        @SuppressWarnings("unchecked")
        default void setUnchecked(Object value) {
            if (value.getClass() != getType()) {
                throw new ClassCastException(value.getClass() + " cannot be cast to " + getType());
            }
            set((T) value);
        }

        @Override
        default void set(IExpressionNode node) {
            setUnchecked(((IExpressionNode.INodeObject<?>) node).evaluate());
        }
    }
}
