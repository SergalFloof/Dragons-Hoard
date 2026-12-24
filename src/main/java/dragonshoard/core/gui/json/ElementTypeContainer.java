package buildcraft.lib.gui.json;

import dragonshoard.core.expression.FunctionContext;
import buildcraft.lib.gui.IGuiElement;
import buildcraft.lib.gui.elem.GuiElementContainerResizing;
import buildcraft.lib.gui.elem.GuiElementContainerScissor;
import buildcraft.lib.gui.pos.IGuiArea;
import buildcraft.lib.gui.pos.IGuiPosition;

public class ElementTypeContainer extends ElementType {
  public static final String NAME = "buildcraftlib:container";
  public static final ElementTypeContainer INSTANCE = new ElementTypeContainer();

  private ElementTypeContainer() {
    super("buildcraftlib:container");
  }

  protected IGuiElement deserialize0(BuildCraftJsonGui gui, IGuiPosition parent, JsonGuiInfo info, JsonGuiElement json) {
    FunctionContext ctx = createContext(json);
    boolean scissor = resolveEquationBool(json, "limit", ctx, false);
    if (scissor) {
      IGuiArea area = resolveArea(json, "area", parent, ctx);
      return (IGuiElement)new GuiElementContainerScissor(gui, area);
    }
    IGuiPosition pos = resolvePosition(json, "pos", parent, ctx);
    return (IGuiElement)new GuiElementContainerResizing(gui, pos);
  }
}
