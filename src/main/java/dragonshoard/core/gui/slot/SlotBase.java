
package dragonshoard.core.gui.slot;

import dragonshoard.core.tile.item.IItemHandlerAdv;
import dragonshoard.core.tile.item.ItemHandlerSimple;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class SlotBase extends SlotItemHandler {

    public final int handlerIndex;
    public final IItemHandlerAdv itemHandler;

    public SlotBase(
            IItemHandlerAdv itemHandler,
            int slotIndex,
            int posX,
            int posY
    ) {
        super(itemHandler, slotIndex, posX, posY);
        this.handlerIndex = slotIndex;
        this.itemHandler = itemHandler;
    }

    public boolean canShift() {
        return true;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return itemHandler.canSet(handlerIndex, stack);
    }

    public ItemStack insert(ItemStack stack, boolean simulate) {
        return itemHandler.insertItem(handlerIndex, stack, simulate);
    }

    @Override
    public void setChanged() {
        super.setChanged();

        if (itemHandler instanceof ItemHandlerSimple simple) {
            simple.setStackInSlot(handlerIndex, getItem());
        }
    }
}
