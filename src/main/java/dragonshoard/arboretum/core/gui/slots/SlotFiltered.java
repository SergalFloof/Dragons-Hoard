
package dragonshoard.arboretum.core.gui.slots;

import dragonshoard.arboretum.core.tiles.IFilterSlotDelegate;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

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
