package dragonshoard.core.expression.node.condition;

import dragonshoard.core.expression.ExpressionDebugManager;
import dragonshoard.core.expression.api.IConstantNode;
import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;

public class NodeConditionalObject<T>
  implements IExpressionNode.INodeObject<T>, IDependantNode
{
  private final IExpressionNode.INodeBoolean condition;
  private final IExpressionNode.INodeObject<T> ifTrue;
  private final IExpressionNode.INodeObject<T> ifFalse;

  public NodeConditionalObject(IExpressionNode.INodeBoolean condition, IExpressionNode.INodeObject<T> ifTrue, IExpressionNode.INodeObject<T> ifFalse) {
    this.condition = condition;
    this.ifTrue = ifTrue;
    this.ifFalse = ifFalse;
  }

  public Class<T> getType() {
    return this.ifTrue.getType();
  }

  public T evaluate() {
    return this.condition.evaluate() ? (T)this.ifTrue.evaluate() : (T)this.ifFalse.evaluate();
  }

  public IExpressionNode.INodeObject<T> inline() {
    ExpressionDebugManager.debugStart("Inlining " + this);
    IExpressionNode.INodeBoolean c = this.condition.inline();
    IExpressionNode.INodeObject<T> t = this.ifTrue.inline();
    IExpressionNode.INodeObject<T> f = this.ifFalse.inline();
    if (c instanceof IConstantNode) {
      IExpressionNode.INodeObject<T> val = c.evaluate() ? t : f;
      ExpressionDebugManager.debugEnd("Fully inlined to " + val);
      return val;
    }  if (c != this.condition || t != this.ifTrue || f != this.ifFalse) {
      NodeConditionalObject<T> val = new NodeConditionalObject(c, t, f);
      ExpressionDebugManager.debugEnd("Partially inlined to " + val);
      return val;
    }
    ExpressionDebugManager.debugEnd("Unable to inline at all!");
    return this;
  }

  public void visitDependants(IDependancyVisitor visitor) {
    visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.condition, (IExpressionNode)this.ifTrue, (IExpressionNode)this.ifFalse });
  }

  public String toString() {
    return "(" + this.condition + ") ? (" + this.ifTrue + ") : (" + this.ifFalse + ")";
  }
}
