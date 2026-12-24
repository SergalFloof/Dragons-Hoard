package buildcraft.lib.gui.elem;

import buildcraft.lib.gui.BuildCraftGui;
import buildcraft.lib.gui.IGuiElement;
import buildcraft.lib.gui.pos.IGuiPosition;
import java.util.List;

public class GuiElementContainerResizing extends GuiElementContainer2 {
  public final IGuiPosition childRoot;
  private double minX;
  private double minY;
  private double maxX;
  private double maxY;

  public GuiElementContainerResizing(BuildCraftGui gui, IGuiPosition childRoot) {
    super(gui);
    this.childRoot = childRoot;
    this.minX = this.maxX = childRoot.getX();
    this.minY = this.maxY = childRoot.getY();
  }

  public IGuiPosition getChildElementPosition() {
    return this.childRoot;
  }

  public double getX() {
    return this.childRoot.getX() + this.minX;
  }

  public double getY() {
    return this.childRoot.getY() + this.minY;
  }

  public double getWidth() {
    return this.maxX - this.minX;
  }

  public double getHeight() {
    return this.maxY - this.minY;
  }

  public void calculateSizes() {
    this.maxX = this.minX = this.maxY = this.minY = 0.0D;

    double x = this.childRoot.getX();
    double y = this.childRoot.getY();
    double x1 = x, x0 = x1;
    double y1 = y, y0 = y1;
    for (IGuiElement elem : getChildElements()) {
      x0 = Math.min(x0, elem.getX());
      y0 = Math.min(y0, elem.getY());
      x1 = Math.max(x1, elem.getEndX());
      y1 = Math.max(y1, elem.getEndY());
    }
    this.minX = x0 - x;
    this.maxX = x1 - x;
    this.minY = y0 - y;
    this.maxY = y1 - y;
  }

  public void drawBackground(float partialTicks) {
    for (IGuiElement elem : getChildElements()) {
      elem.drawBackground(partialTicks);
    }
  }

  public void drawForeground(float partialTicks) {
    for (IGuiElement elem : getChildElements()) {
      elem.drawForeground(partialTicks);
    }
  }

  public void addToolTips(List<ToolTip> tooltips) {
    super.addToolTips(tooltips);
  }
}
