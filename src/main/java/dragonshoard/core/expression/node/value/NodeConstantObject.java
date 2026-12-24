package dragonshoard.core.expression.node.value;

import dragonshoard.core.expression.api.IConstantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import java.util.Objects;

public final class NodeConstantObject<T>
  implements IExpressionNode.INodeObject<T>, IConstantNode
{
	public static final NodeConstantObject<String> EMPTY_STRING =
		    new NodeConstantObject<>(String.class, "");
	
  public final Class<T> type;
  public final T value;

  public NodeConstantObject(Class<T> type, T value) {
    this.type = type;
    this.value = value;
  }

  public Class<T> getType() {
    return this.type;
  }

  public T evaluate() {
    return this.value;
  }

  public IExpressionNode.INodeObject<T> inline() {
    return this;
  }

  public String toString() {
    return (this.value instanceof String) ? ("'" + this.value + "'") : this.value.toString();
  }

  public int hashCode() {
    return Objects.hashCode(this.value);
  }

  @SuppressWarnings("rawtypes")
public boolean equals(Object obj) {
    if (obj == this) return true;
    if (obj == null || obj.getClass() != getClass()) {
      return false;
    }
    NodeConstantObject<?> other = (NodeConstantObject)obj;
    return (getType() == other.getType() && Objects.equals(this.value, other.value));
  }
}
