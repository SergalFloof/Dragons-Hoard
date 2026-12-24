package buildcraft.lib.gui.json;

import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.expression.api.IExpressionNode;
import buildcraft.lib.gui.IGuiElement;
import buildcraft.lib.gui.elem.GuiElementSlotMover;
import buildcraft.lib.gui.pos.IGuiPosition;
import com.google.gson.JsonSyntaxException;
import net.minecraft.inventory.Slot;

public class ElementTypeSlot
  extends ElementType
{
  public static final String NAME = "buildcraftlib:slot";
  public static final ElementTypeSlot INSTANCE = new ElementTypeSlot();

  public ElementTypeSlot() {
    super("buildcraftlib:slot");
  }

  protected IGuiElement deserialize0(BuildCraftJsonGui gui, IGuiPosition parent, JsonGuiInfo info, JsonGuiElement json) {
    FunctionContext ctx = createContext(json);

    String slotName = json.properties.get("slot");
    IGuiPosition pos = resolvePosition(json, "pos", parent, ctx);
    Slot slot = (Slot)gui.properties.get(slotName, Slot.class);
    IExpressionNode.INodeBoolean visible = getEquationBool(json, "visible", ctx, true);

    if (slot != null) {
      return (IGuiElement)new GuiElementSlotMover(gui, pos, visible, slot);
    }
    InventorySlotHolder holder = (InventorySlotHolder)gui.properties.get(slotName, InventorySlotHolder.class);
    if (holder == null) {
      throw new JsonSyntaxException("Unknown slot '" + slotName + "'");
    }
    int index = resolveEquationInt(json, "index", ctx);

    if (index < 0 || index >= holder.slots.length) {
      throw new JsonSyntaxException("Invalid slot index! (" + index + ", min = 0, max = " + (holder.slots.length - 1) + ")");
    }

    return (IGuiElement)new GuiElementSlotMover(gui, pos, visible, holder.slots[index]);
  }
}
