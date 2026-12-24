package dragonshoard.core.expression.node.cast;

import dragonshoard.core.expression.NodeInliningHelper;
import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.node.value.NodeConstantDouble;
import java.util.function.Function;

public class NodeCastLongToDouble
  implements IExpressionNode.INodeDouble, IDependantNode
{
  private final IExpressionNode.INodeLong from;

  public NodeCastLongToDouble(IExpressionNode.INodeLong from) {
    this.from = from;
  }

  public double evaluate() {
    return this.from.evaluate();
  }

  public IExpressionNode.INodeDouble inline() {
	    return NodeInliningHelper.<
	            IExpressionNode.INodeLong,
	            IExpressionNode.INodeDouble
	            >tryInline(
	        this,
	        this.from,
	        NodeCastLongToDouble::new,
	        f -> new NodeConstantDouble(f.evaluate())
	    );
	}

  public void visitDependants(IDependancyVisitor visitor) {
    visitor.dependOn((IExpressionNode)this.from);
  }

  public String toString() {
    return "_long_to_double( " + this.from + " )";
  }
}
