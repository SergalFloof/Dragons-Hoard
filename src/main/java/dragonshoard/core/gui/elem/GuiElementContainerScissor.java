package buildcraft.lib.gui.elem;

import buildcraft.lib.gui.BuildCraftGui;
import buildcraft.lib.gui.IGuiElement;
import buildcraft.lib.gui.json.BuildCraftJsonGui;
import buildcraft.lib.gui.pos.IGuiArea;
import buildcraft.lib.misc.GuiUtil;

public class GuiElementContainerScissor
  extends GuiElementContainer2
{
  public final IGuiArea area;

  public GuiElementContainerScissor(BuildCraftJsonGui gui, IGuiArea area) {
    super((BuildCraftGui)gui);
    this.area = area;
  }

  public double getX() {
    return this.area.getX();
  }

  public double getY() {
    return this.area.getY();
  }

  public double getWidth() {
    return this.area.getWidth();
  }

  public double getHeight() {
    return this.area.getHeight();
  }

  public void drawBackground(float partialTicks) {
    try (GuiUtil.AutoGlScissor s = GuiUtil.scissor(this.area)) {
      for (IGuiElement elem : getChildElements()) {
        elem.drawBackground(partialTicks);
      }
    }
  }

  public void drawForeground(float partialTicks) {
    try (GuiUtil.AutoGlScissor s = GuiUtil.scissor(this.area)) {
      for (IGuiElement elem : getChildElements())
        elem.drawForeground(partialTicks);
    }
  }
}
