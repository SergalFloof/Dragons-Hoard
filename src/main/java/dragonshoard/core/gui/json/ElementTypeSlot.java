package dragonshoard.core.gui.json;

import com.google.gson.JsonSyntaxException;

import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.elem.GuiElementSlotMover;
import dragonshoard.core.gui.pos.IGuiPosition;

import net.minecraft.world.inventory.Slot;

public class ElementTypeSlot extends ElementType {

    public static final String NAME = "buildcraftlib:slot";
    public static final ElementTypeSlot INSTANCE =
            new ElementTypeSlot();

    public ElementTypeSlot() {
        super(NAME);
    }

    @Override
    protected IGuiElement deserialize0(
            BuildCraftJsonGui gui,
            IGuiPosition parent,
            JsonGuiInfo info,
            JsonGuiElement json
    ) {
        FunctionContext ctx = createContext(json);

        String slotName = json.properties.get("slot");
        IGuiPosition pos = resolvePosition(json, "pos", parent, ctx);

        Slot slot = gui.properties.get(slotName, Slot.class);

        IExpressionNode.INodeBoolean visible =
                getEquationBool(json, "visible", ctx, true);

        if (slot != null) {
            return new GuiElementSlotMover(
                    gui, pos, visible, slot
            );
        }

        InventorySlotHolder holder =
                gui.properties.get(slotName, InventorySlotHolder.class);

        if (holder == null) {
            throw new JsonSyntaxException(
                    "Unknown slot '" + slotName + "'"
            );
        }

        int index = resolveEquationInt(json, "index", ctx);

        if (index < 0 || index >= holder.slots.length) {
            throw new JsonSyntaxException(
                    "Invalid slot index! (" + index
                    + ", min = 0, max = "
                    + (holder.slots.length - 1) + ")"
            );
        }

        return new GuiElementSlotMover(
                gui, pos, visible, holder.slots[index]
        );
    }
}