
package dragonshoard.arboretum.core.gui.slots;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class SlotWorking extends SlotForestry {

    public SlotWorking(Container inventory, int slotIndex, int x, int y) {
        super(inventory, slotIndex, x, y);
        blockShift();
    }

    @Override
    public boolean mayPlace(ItemStack itemStack) {
        return false;
    }

    @Override
    public void onTake(Player player, ItemStack itemStack) {
        // Items cannot be taken from a working slot.
    }

    @Override
    public boolean mayPickup(Player player) {
        return false;
    }

    @Override
    public ItemStack remove(int amount) {
        return ItemStack.EMPTY;
    }
}
