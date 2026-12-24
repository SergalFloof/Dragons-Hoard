package dragonshoard.core.expression.node.value;

import dragonshoard.core.expression.api.IExpressionNode;

public interface ITickableNode {
  void refresh();

  void tick();

  public static interface Source {
    ITickableNode createTickable();

    void setSource(IExpressionNode param1IExpressionNode);
  }
}
