package dragonshoard.core.gui;

import buildcraft.lib.gui.pos.IGuiArea;
import java.util.List;

public class GuiElementSimple
  implements IGuiElement
{
  public final BuildCraftGui gui;
  private final IGuiArea element;
  public String name = null;

  public GuiElementSimple(BuildCraftGui gui, IGuiArea element) {
    this.gui = gui;
    this.element = element;
  }

  public double getX() {
    return this.element.getX();
  }

  public double getY() {
    return this.element.getY();
  }

  public double getWidth() {
    return this.element.getWidth();
  }

  public double getHeight() {
    return this.element.getHeight();
  }

  public String getDebugInfo(List<String> info) {
    return (this.name == null) ? toString() : this.name;
  }
}
