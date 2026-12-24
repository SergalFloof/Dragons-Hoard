package buildcraft.lib.gui;

import buildcraft.lib.gui.pos.IGuiPosition;

@FunctionalInterface
public interface ISimpleDrawable
{
  void drawAt(double paramDouble1, double paramDouble2);

  default void drawAt(IGuiPosition element) {
    drawAt(element.getX(), element.getY());
  }

  default ISimpleDrawable andThen(ISimpleDrawable after) {
    ISimpleDrawable t = this;
    return (x, y) -> {
        t.drawAt(x, y);
        after.drawAt(x, y);
      };
  }
}
