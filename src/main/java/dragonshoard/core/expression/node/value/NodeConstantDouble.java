package dragonshoard.core.expression.node.value;

import dragonshoard.core.expression.api.IConstantNode;
import dragonshoard.core.expression.api.IExpressionNode;

public final class NodeConstantDouble
  implements IExpressionNode.INodeDouble, IConstantNode
{
  public static final NodeConstantDouble ZERO = new NodeConstantDouble(0.0D);
  public static final NodeConstantDouble ONE = new NodeConstantDouble(1.0D);

  public final double value;

  public NodeConstantDouble(double value) {
    this.value = value;
  }

  public static NodeConstantDouble of(double value) {
    return new NodeConstantDouble(value);
  }

  public double evaluate() {
    return this.value;
  }

  public IExpressionNode.INodeDouble inline() {
    return this;
  }

  public String toString() {
    return Double.toString(this.value) + "D";
  }

  public int hashCode() {
    return Double.hashCode(this.value);
  }

  public boolean equals(Object obj) {
    if (this == obj) return true;
    if (obj == null) return false;
    if (getClass() != obj.getClass()) return false;
    return (this.value == ((NodeConstantDouble)obj).value);
  }
}
