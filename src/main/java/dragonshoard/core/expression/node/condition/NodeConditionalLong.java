package dragonshoard.core.expression.node.condition;

import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.node.value.NodeConstantBoolean;
import dragonshoard.core.expression.node.value.NodeConstantLong;

public class NodeConditionalLong
  implements IExpressionNode.INodeLong, IDependantNode
{
  private final IExpressionNode.INodeBoolean condition;
  private final IExpressionNode.INodeLong ifTrue;
  private final IExpressionNode.INodeLong ifFalse;

  public NodeConditionalLong(IExpressionNode.INodeBoolean condition, IExpressionNode.INodeLong ifTrue, IExpressionNode.INodeLong ifFalse) {
    this.condition = condition;
    this.ifTrue = ifTrue;
    this.ifFalse = ifFalse;
  }

  public long evaluate() {
    return this.condition.evaluate() ? this.ifTrue.evaluate() : this.ifFalse.evaluate();
  }

  public IExpressionNode.INodeLong inline() {
    IExpressionNode.INodeBoolean c = this.condition.inline();
    IExpressionNode.INodeLong t = this.ifTrue.inline();
    IExpressionNode.INodeLong f = this.ifFalse.inline();
    if (c instanceof NodeConstantBoolean && t instanceof NodeConstantLong && f instanceof NodeConstantLong) {
      return (IExpressionNode.INodeLong)new NodeConstantLong(((NodeConstantBoolean)c).value ? ((NodeConstantLong)t).value : ((NodeConstantLong)f).value);
    }
    if (c != this.condition || t != this.ifTrue || f != this.ifFalse)
      return new NodeConditionalLong(c, t, f);
    if (c instanceof NodeConstantBoolean) {
      return ((NodeConstantBoolean)c).value ? t : f;
    }
    return this;
  }

  public void visitDependants(IDependancyVisitor visitor) {
    visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.condition, (IExpressionNode)this.ifTrue, (IExpressionNode)this.ifFalse });
  }

  public String toString() {
    return "(" + this.condition + ") ? (" + this.ifTrue + ") : (" + this.ifFalse + ")";
  }
}
