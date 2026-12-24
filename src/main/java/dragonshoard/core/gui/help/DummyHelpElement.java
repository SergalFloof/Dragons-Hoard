package dragonshoard.core.gui.help;


import java.util.List;

import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.elem.ToolTip;
import dragonshoard.core.gui.pos.IGuiArea;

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

  @Override
  public void addToolTips(List<ToolTip> tooltips) {
	// TODO Auto-generated method stub
	
  }
}
