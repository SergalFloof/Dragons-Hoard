package dragonshoard.core.expression.node.condition;

import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.node.value.NodeConstantBoolean;

public class NodeConditionalBoolean
  implements IExpressionNode.INodeBoolean, IDependantNode
{
  private final IExpressionNode.INodeBoolean condition;
  private final IExpressionNode.INodeBoolean ifTrue;
  private final IExpressionNode.INodeBoolean ifFalse;

  public NodeConditionalBoolean(IExpressionNode.INodeBoolean condition, IExpressionNode.INodeBoolean ifTrue, IExpressionNode.INodeBoolean ifFalse) {
    this.condition = condition;
    this.ifTrue = ifTrue;
    this.ifFalse = ifFalse;
  }

  public boolean evaluate() {
    return this.condition.evaluate() ? this.ifTrue.evaluate() : this.ifFalse.evaluate();
  }

  public IExpressionNode.INodeBoolean inline() {
    IExpressionNode.INodeBoolean c = this.condition.inline();
    IExpressionNode.INodeBoolean t = this.ifTrue.inline();
    IExpressionNode.INodeBoolean f = this.ifFalse.inline();
    if (c instanceof NodeConstantBoolean)
      return ((NodeConstantBoolean)c).value ? t : f;
    if (c != this.condition || t != this.ifTrue || f != this.ifFalse)
      return new NodeConditionalBoolean(c, t, f);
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
