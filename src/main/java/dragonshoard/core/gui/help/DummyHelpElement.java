package buildcraft.lib.gui.help;

import buildcraft.lib.gui.IGuiElement;
import buildcraft.lib.gui.pos.IGuiArea;
import java.util.List;

public class DummyHelpElement
  implements IGuiElement
{
  public final IGuiArea area;
  public final ElementHelpInfo help;

  public DummyHelpElement(IGuiArea area, ElementHelpInfo help) {
    this.area = area;
    this.help = help;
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

  public void addHelpElements(List<ElementHelpInfo.HelpPosition> elements) {
    elements.add(this.help.target(this.area));
  }
}
