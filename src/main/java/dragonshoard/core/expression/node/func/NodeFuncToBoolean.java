package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;

public class NodeFuncToBoolean
  implements INodeFunc.INodeFuncBoolean, IExpressionNode.INodeBoolean
{
  private final String name;
  private final IFuncToBoolean func;

  public NodeFuncToBoolean(String name, IFuncToBoolean func) {
    this.name = name;
    this.func = func;
  }

  public boolean evaluate() {
    return this.func.apply();
  }

  public IExpressionNode.INodeBoolean inline() {
    return this;
  }

  public IExpressionNode.INodeBoolean getNode(INodeStack stack) throws InvalidExpressionException {
    return this;
  }

  public String toString() {
    return "[ -> boolean] { " + this.name + " }";
  }

  public static interface IFuncToBoolean {
    boolean apply();
  }
}
