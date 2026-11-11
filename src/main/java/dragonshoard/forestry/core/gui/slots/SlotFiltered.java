
package dragonshoard.forestry.core.gui.slots;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.core.tiles.IFilterSlotDelegate;

public class SlotFiltered extends SlotWatched {

    public SlotFiltered(
            Container inventory,
            int slotIndex,
            int xPos,
            int yPos
    ) {
        super(inventory, slotIndex, xPos, yPos);
    }

    @Override
    public boolean mayPlace(ItemStack itemStack) {
        if (container instanceof IFilterSlotDelegate delegate) {
            return delegate.canSlotAccept(getSlotIndex(), itemStack);
        }

        return super.mayPlace(itemStack);
    }
}
