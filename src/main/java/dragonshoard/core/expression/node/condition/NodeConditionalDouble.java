package dragonshoard.core.expression.node.condition;

import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.node.value.NodeConstantBoolean;
import dragonshoard.core.expression.node.value.NodeConstantDouble;

public class NodeConditionalDouble
  implements IExpressionNode.INodeDouble, IDependantNode
{
  private final IExpressionNode.INodeBoolean condition;
  private final IExpressionNode.INodeDouble ifTrue;
  private final IExpressionNode.INodeDouble ifFalse;

  public NodeConditionalDouble(IExpressionNode.INodeBoolean condition, IExpressionNode.INodeDouble ifTrue, IExpressionNode.INodeDouble ifFalse) {
    this.condition = condition;
    this.ifTrue = ifTrue;
    this.ifFalse = ifFalse;
  }

  public double evaluate() {
    return this.condition.evaluate() ? this.ifTrue.evaluate() : this.ifFalse.evaluate();
  }

  public IExpressionNode.INodeDouble inline() {
    IExpressionNode.INodeBoolean c = this.condition.inline();
    IExpressionNode.INodeDouble t = this.ifTrue.inline();
    IExpressionNode.INodeDouble f = this.ifFalse.inline();
    if (c instanceof NodeConstantBoolean && t instanceof NodeConstantDouble && f instanceof NodeConstantDouble) {
      return (IExpressionNode.INodeDouble)new NodeConstantDouble(((NodeConstantBoolean)c).value ? ((NodeConstantDouble)t).value : ((NodeConstantDouble)f).value);
    }
    if (c != this.condition || t != this.ifTrue || f != this.ifFalse)
      return new NodeConditionalDouble(c, t, f);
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
