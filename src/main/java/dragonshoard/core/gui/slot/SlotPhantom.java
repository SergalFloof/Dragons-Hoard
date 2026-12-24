
package dragonshoard.core.gui.slot;

import dragonshoard.core.tile.item.IItemHandlerAdv;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class SlotPhantom extends SlotBase implements IPhantomSlot {

    private final boolean canAdjustCount;

    public SlotPhantom(
            IItemHandlerAdv itemHandler,
            int slotIndex,
            int posX,
            int posY,
            boolean adjustableCount
    ) {
        super(itemHandler, slotIndex, posX, posY);
        this.canAdjustCount = adjustableCount;
    }

    public SlotPhantom(
            IItemHandlerAdv itemHandler,
            int slotIndex,
            int posX,
            int posY
    ) {
        this(itemHandler, slotIndex, posX, posY, true);
    }

    @Override
    public boolean canAdjustCount() {
        return canAdjustCount;
    }

    @Override
    public boolean mayPickup(Player player) {
        return false;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}
