package dragonshoard.core.expression.api;

public interface IDependancyVisitor {
    void dependOn(IExpressionNode node);

    void dependOn(IExpressionNode... nodes);

    void dependOnNodes(Iterable<? extends IExpressionNode> nodes);

    void dependOn(IDependantNode node);

    void dependOn(IDependantNode... nodes);

    void dependOnChildren(Iterable<? extends IDependantNode> nodes);

    void dependOnExplictly(IExpressionNode node);

    void dependOnUnknown();
}
