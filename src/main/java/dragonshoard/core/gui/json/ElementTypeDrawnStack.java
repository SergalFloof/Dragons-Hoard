package buildcraft.lib.gui.json;

import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.expression.api.IExpressionNode;
import buildcraft.lib.gui.GuiStack;
import buildcraft.lib.gui.IGuiElement;
import buildcraft.lib.gui.ISimpleDrawable;
import buildcraft.lib.gui.elem.GuiElementDrawable;
import buildcraft.lib.gui.pos.IGuiArea;
import buildcraft.lib.gui.pos.IGuiPosition;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.JsonUtils;

public class ElementTypeDrawnStack
  extends ElementType {
  public static final String NAME = "buildcraftlib:drawable/stack";
  public static final ElementTypeDrawnStack INSTANCE = new ElementTypeDrawnStack();

  private ElementTypeDrawnStack() {
    super("buildcraftlib:drawable/stack");
  }

  protected IGuiElement deserialize0(BuildCraftJsonGui gui, IGuiPosition parent, JsonGuiInfo info, JsonGuiElement json) {
    FunctionContext ctx = createContext(json);
    IGuiPosition pos = resolvePosition(json, "pos", parent, ctx);

    IExpressionNode.INodeBoolean visible = getEquationBool(json, "visible", ctx, true);
    boolean foreground = resolveEquationBool(json, "foreground", ctx, false);

    Item item = JsonUtils.func_188180_i(json.json, "id");
    int meta = resolveEquationInt(json, "meta", ctx);
    ItemStack stack = new ItemStack(item, 1, meta);

    GuiStack guiStack = new GuiStack(stack);
    IGuiArea area = IGuiArea.create(pos, 16.0D, 16.0D);
    return (IGuiElement)new GuiElementDrawable(gui, area, (ISimpleDrawable)guiStack, foreground, visible);
  }
}
