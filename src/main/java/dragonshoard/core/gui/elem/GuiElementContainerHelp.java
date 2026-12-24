package buildcraft.lib.gui.elem;

import buildcraft.lib.gui.BuildCraftGui;
import buildcraft.lib.gui.IGuiElement;
import buildcraft.lib.gui.pos.IGuiPosition;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Deprecated
public class GuiElementContainerHelp
  implements IGuiElement
{
  public final BuildCraftGui gui;
  private final IGuiPosition position;
  private final List<IGuiElement> internalElements = new ArrayList<>();

  private double width;

  public GuiElementContainerHelp(BuildCraftGui gui, IGuiPosition position) {
    this.gui = gui;
    this.position = position;
  }
  private double height; private boolean calc = false;
  private void recalcSize() {
    this.calc = true;
    this.width = 0.0D;
    this.height = 0.0D;
    double w = 0.0D;
    double h = 0.0D;
    for (IGuiElement element : this.internalElements) {
      w = Math.max(w, element.getEndX());
      h = Math.max(h, element.getEndY());
    }
    this.width = w;
    this.height = h;
    this.calc = false;
  }

  public void add(IGuiElement element) {
    this.internalElements.add(element);
    recalcSize();
  }

  public void addAll(IGuiElement... elements) {
    Collections.addAll(this.internalElements, elements);
    recalcSize();
  }

  public void addAll(Collection<IGuiElement> elements) {
    this.internalElements.addAll(elements);
    recalcSize();
  }

  public double getX() {
    return this.calc ? 0.0D : this.position.getX();
  }

  public double getY() {
    return this.calc ? 0.0D : this.position.getY();
  }

  public double getWidth() {
    return this.width;
  }

  public double getHeight() {
    return this.height;
  }

  public void drawBackground(float partialTicks) {
    for (IGuiElement element : this.internalElements) {
      element.drawBackground(partialTicks);
    }
  }

  public void drawForeground(float partialTicks) {
    for (IGuiElement element : this.internalElements) {
      element.drawForeground(partialTicks);
    }
  }

  public void addToolTips(List<ToolTip> tooltips) {
    for (IGuiElement element : this.internalElements)
      element.addToolTips(tooltips);
  }
}
