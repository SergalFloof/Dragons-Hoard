package dragonshoard.core.expression.node.cast;

import dragonshoard.core.expression.NodeInliningHelper;
import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.node.value.NodeConstantObject;
import java.util.function.Function;

public class NodeCastToString
  implements IExpressionNode.INodeObject<String>, IDependantNode
{
  private final IExpressionNode from;

  public NodeCastToString(IExpressionNode from) {
    this.from = from;
  }

  public Class<String> getType() {
    return String.class;
  }

  public String evaluate() {
    return this.from.evaluateAsString();
  }

  public IExpressionNode.INodeObject<String> inline() {
    return (IExpressionNode.INodeObject<String>)NodeInliningHelper.tryInline((IExpressionNode)this, this.from, NodeCastToString::new, f -> new NodeConstantObject(String.class, f.evaluateAsString()));
  }

  public void visitDependants(IDependancyVisitor visitor) {
    visitor.dependOn(this.from);
  }

  public String toString() {
    return "_to_string(" + this.from + ")";
  }
}
