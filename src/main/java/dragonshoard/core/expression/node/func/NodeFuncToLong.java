package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;

public class NodeFuncToLong
  implements INodeFunc.INodeFuncLong, IExpressionNode.INodeLong
{
  private final String name;
  private final IFuncToLong func;

  public NodeFuncToLong(String name, IFuncToLong func) {
    this.name = name;
    this.func = func;
  }

  public long evaluate() {
    return this.func.apply();
  }

  public IExpressionNode.INodeLong inline() {
    return this;
  }

  public IExpressionNode.INodeLong getNode(INodeStack stack) throws InvalidExpressionException {
    return this;
  }

  public String toString() {
    return "[ -> long] { " + this.name + " }";
  }

  public static interface IFuncToLong {
    long apply();
  }
}
