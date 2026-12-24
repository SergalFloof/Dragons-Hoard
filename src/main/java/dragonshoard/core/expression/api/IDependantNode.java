package dragonshoard.core.expression.api;

public interface IDependantNode {
    void visitDependants(IDependancyVisitor visitor);
}
