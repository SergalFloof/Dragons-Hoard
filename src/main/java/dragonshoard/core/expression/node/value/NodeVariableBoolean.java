package dragonshoard.core.expression.node.value;

import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.IVariableNode;

public class NodeVariableBoolean
  extends NodeVariable
  implements IVariableNode.IVariableNodeBoolean, IDependantNode
{
  public boolean value;
  private IExpressionNode.INodeBoolean src = null;

  public NodeVariableBoolean(String name) {
    super(name);
  }

  public boolean evaluate() {
    return (this.src != null) ? this.src.evaluate() : this.value;
  }

  public IExpressionNode.INodeBoolean inline() {
    if (this.isConst)
      return NodeConstantBoolean.of(this.value);
    if (this.src != null) {
      return this.src.inline();
    }
    return (IExpressionNode.INodeBoolean)this;
  }

  public void set(boolean value) {
    this.value = value;
  }

  public void setConstantSource(IExpressionNode source) {
    if (this.src != null) {
      throw new IllegalStateException("Already have a constant source");
    }
    this.src = (IExpressionNode.INodeBoolean)source;
  }

  public void visitDependants(IDependancyVisitor visitor) {
    if (this.src != null) {
      visitor.dependOn((IExpressionNode)this.src);
    } else {
      visitor.dependOnExplictly((IExpressionNode)this);
    }
  }
}
