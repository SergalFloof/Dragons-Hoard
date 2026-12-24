package dragonshoard.core.expression.node.value;

import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.IVariableNode;

public class NodeVariableDouble
  extends NodeVariable
  implements IVariableNode.IVariableNodeDouble, IDependantNode
{
  public double value;
  private IExpressionNode.INodeDouble src;

  public NodeVariableDouble(String name) {
    super(name);
  }

  public double evaluate() {
    return (this.src != null) ? this.src.evaluate() : this.value;
  }

  public IExpressionNode.INodeDouble inline() {
    if (this.isConst)
      return new NodeConstantDouble(this.value);
    if (this.src != null) {
      return this.src.inline();
    }
    return (IExpressionNode.INodeDouble)this;
  }

  public void set(double value) {
    this.value = value;
  }

  public void setConstantSource(IExpressionNode source) {
    if (this.src != null) {
      throw new IllegalStateException("Already have a constant source");
    }
    this.src = (IExpressionNode.INodeDouble)source;
  }

  public void visitDependants(IDependancyVisitor visitor) {
    if (this.src != null) {
      visitor.dependOn((IExpressionNode)this.src);
    } else {
      visitor.dependOnExplictly((IExpressionNode)this);
    }
  }
}
