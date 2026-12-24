package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;

public class NodeFuncToDouble
  implements INodeFunc.INodeFuncDouble, IExpressionNode.INodeDouble
{
  private final String name;
  private final IFuncToDouble func;

  public NodeFuncToDouble(String name, IFuncToDouble func) {
    this.name = name;
    this.func = func;
  }

  public double evaluate() {
    return this.func.apply();
  }

  public IExpressionNode.INodeDouble inline() {
    return this;
  }

  public IExpressionNode.INodeDouble getNode(INodeStack stack) throws InvalidExpressionException {
    return this;
  }

  public String toString() {
    return "[ -> double] { " + this.name + " }";
  }

  public static interface IFuncToDouble {
    double apply();
  }
}
