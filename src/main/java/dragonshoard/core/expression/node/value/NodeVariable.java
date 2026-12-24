package dragonshoard.core.expression.node.value;

import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.IVariableNode;
import java.util.Locale;

public abstract class NodeVariable
  implements IVariableNode
{
  public final String name;
  protected boolean isConst = false;

  public NodeVariable(String name) {
    this.name = name.toLowerCase(Locale.ROOT);
  }

  public void setConstant(boolean isConst) {
    this.isConst = isConst;
  }

  public boolean isConstant() {
    return this.isConst;
  }

  public abstract void setConstantSource(IExpressionNode paramIExpressionNode);

  public String toString() {
    return "variable: " + this.name + " = " + evaluateAsString();
  }
}
