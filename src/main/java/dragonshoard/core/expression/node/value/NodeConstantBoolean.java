package dragonshoard.core.expression.node.value;

import dragonshoard.core.expression.api.IConstantNode;
import dragonshoard.core.expression.api.IExpressionNode;

public enum NodeConstantBoolean
  implements IExpressionNode.INodeBoolean, IConstantNode
{
  TRUE(true),
  FALSE(false);

  public final boolean value;

  NodeConstantBoolean(boolean b) {
    this.value = b;
  }

  public static NodeConstantBoolean get(boolean value) {
    return of(value);
  }

  public static NodeConstantBoolean of(boolean value) {
    if (value) {
      return TRUE;
    }
    return FALSE;
  }

  public boolean evaluate() {
    return this.value;
  }

  public IExpressionNode.INodeBoolean inline() {
    return this;
  }

  public NodeConstantBoolean invert() {
    return of(!this.value);
  }
}
