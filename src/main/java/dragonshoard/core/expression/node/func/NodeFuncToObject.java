package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;
import java.util.function.Supplier;

public class NodeFuncToObject<T>
  implements INodeFunc.INodeFuncObject<T>, IExpressionNode.INodeObject<T>
{
  private final String name;
  private final Class<T> type;
  private final Supplier<T> func;

  public NodeFuncToObject(String name, Class<T> type, Supplier<T> func) {
    this.name = name;
    this.type = type;
    this.func = func;
  }

  public Class<T> getType() {
    return this.type;
  }

  public T evaluate() {
    return this.func.get();
  }

  public IExpressionNode.INodeObject<T> getNode(INodeStack stack) throws InvalidExpressionException {
    return this;
  }

  public String toString() {
    return "[ -> " + getType() + "] { " + this.name + " }";
  }
}
