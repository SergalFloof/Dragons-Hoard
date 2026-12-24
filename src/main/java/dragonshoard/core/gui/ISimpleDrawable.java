package dragonshoard.core.gui;

import net.minecraft.client.gui.GuiGraphics;

@FunctionalInterface
public interface ISimpleDrawable
{
  void drawAt(double paramDouble1, double paramDouble2);

  default void drawAt(GuiGraphics graphics, double x, double y) {
	    drawAt(x, y);
	}

  default ISimpleDrawable andThen(ISimpleDrawable after) {
    ISimpleDrawable t = this;
    return (x, y) -> {
        t.drawAt(x, y);
        after.drawAt(x, y);
      };
  }
}
