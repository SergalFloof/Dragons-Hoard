package dragonshoard.core.expression.node.value;

import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.IVariableNode;

public class NodeVariableLong
  extends NodeVariable
  implements IVariableNode.IVariableNodeLong, IDependantNode
{
  public long value;
  private IExpressionNode.INodeLong src;

  public NodeVariableLong(String name) {
    super(name);
  }

  public long evaluate() {
    return (this.src != null) ? this.src.evaluate() : this.value;
  }

  public IExpressionNode.INodeLong inline() {
    if (this.isConst)
      return new NodeConstantLong(this.value);
    if (this.src != null) {
      return this.src.inline();
    }
    return (IExpressionNode.INodeLong)this;
  }

  public void set(long value) {
    this.value = value;
  }

  public void setConstantSource(IExpressionNode source) {
    if (this.src != null) {
      throw new IllegalStateException("Already have a constant source");
    }
    this.src = (IExpressionNode.INodeLong)source;
  }

  public void visitDependants(IDependancyVisitor visitor) {
    if (this.src != null) {
      visitor.dependOn((IExpressionNode)this.src);
    } else {
      visitor.dependOnExplictly((IExpressionNode)this);
    }
  }
}
