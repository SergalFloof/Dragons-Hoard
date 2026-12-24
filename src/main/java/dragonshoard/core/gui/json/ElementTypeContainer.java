package dragonshoard.core.gui.json;

import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.elem.GuiElementContainerResizing;
import dragonshoard.core.gui.elem.GuiElementContainerScissor;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;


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
