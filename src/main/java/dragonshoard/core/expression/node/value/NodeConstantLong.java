package dragonshoard.core.expression.node.value;

import dragonshoard.core.expression.api.IConstantNode;
import dragonshoard.core.expression.api.IExpressionNode;

public final class NodeConstantLong
  implements IExpressionNode.INodeLong, IConstantNode
{
  public static final NodeConstantLong ZERO = new NodeConstantLong(0L);
  public final long value;

  public NodeConstantLong(long value) {
    this.value = value;
  }

  public static NodeConstantLong of(long value) {
    return new NodeConstantLong(value);
  }

  public long evaluate() {
    return this.value;
  }

  public IExpressionNode.INodeLong inline() {
    return this;
  }

  public String toString() {
    return this.value + "L";
  }

  public int hashCode() {
    return Long.hashCode(this.value);
  }

  public boolean equals(Object obj) {
    if (obj == this) return true;
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    NodeConstantLong other = (NodeConstantLong)obj;
    return (this.value == other.value);
  }
}
