package dragonshoard.core.expression.node.value;

import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.IVariableNode;
import dragonshoard.core.expression.api.NodeType;
import dragonshoard.core.expression.api.NodeTypes;

public class NodeVariableObject<T>
  extends NodeVariable
  implements IVariableNode.IVariableNodeObject<T>, IDependantNode
{
  public final Class<T> type;
  public T value;
  private IExpressionNode.INodeObject<T> src;

  public NodeVariableObject(String name, Class<T> type) {
    super(name);
    this.type = type;
    NodeType<T> nodeType = NodeTypes.getType(type);
    if (nodeType == null) {
      throw new IllegalArgumentException("Unknown NodeType " + type);
    }
    this.value = (T)nodeType.defaultValue;
  }

  public Class<T> getType() {
    return this.type;
  }

  public T evaluate() {
    return (this.src != null) ? (T)this.src.evaluate() : this.value;
  }

  public IExpressionNode.INodeObject<T> inline() {
    if (this.isConst)
      return new NodeConstantObject<>(getType(), this.value);
    if (this.src != null) {
      return this.src.inline();
    }
    return (IExpressionNode.INodeObject<T>)this;
  }

  public void set(T value) {
    this.value = value;
  }

  public void setConstantSource(IExpressionNode source) {
    if (this.src != null) {
      throw new IllegalStateException("Already have a constant source");
    }
    IExpressionNode.INodeObject<?> obj = (IExpressionNode.INodeObject)source;
    if (obj.getType() != getType()) {
      throw new IllegalArgumentException("Cannot convert " + obj.getType() + " to " + getType());
    }
    this.src = (IExpressionNode.INodeObject<T>)source;
  }

  public void visitDependants(IDependancyVisitor visitor) {
    if (this.src != null) {
      visitor.dependOn((IExpressionNode)this.src);
    } else {
      visitor.dependOnExplictly((IExpressionNode)this);
    }
  }
}
