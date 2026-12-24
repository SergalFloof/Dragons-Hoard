package dragonshoard.core.gui;

import dragonshoard.core.gui.elem.ToolTip;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;
import java.util.List;

public class GuiElementToolTip
  extends GuiElementSimple
{
  public final ITooltipElement source;

  public GuiElementToolTip(BuildCraftGui gui, IGuiArea area, ITooltipElement source) {
    super(gui, area);
    this.source = source;
  }

  public void addToolTips(List<ToolTip> tooltips) {
    if (contains((IGuiPosition)this.gui.mouse))
      this.source.addToolTips(tooltips);
  }
}
