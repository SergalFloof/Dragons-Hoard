
package dragonshoard.forestry.core.gui.slots;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.core.inventory.watchers.FakeSlotChangeWatcher;
import dragonshoard.forestry.core.inventory.watchers.FakeSlotPickupWatcher;
import dragonshoard.forestry.core.inventory.watchers.ISlotChangeWatcher;
import dragonshoard.forestry.core.inventory.watchers.ISlotPickupWatcher;

/**
 * Slot with watcher callbacks.
 */
public class SlotWatched extends SlotForestry {

    private ISlotPickupWatcher pickupWatcher = FakeSlotPickupWatcher.instance;
    private ISlotChangeWatcher changeWatcher = FakeSlotChangeWatcher.instance;

    public SlotWatched(Container inventory, int slotIndex, int xPos, int yPos) {
        super(inventory, slotIndex, xPos, yPos);
    }

    public SlotWatched setPickupWatcher(ISlotPickupWatcher pickupWatcher) {
        this.pickupWatcher = pickupWatcher;
        return this;
    }

    public SlotWatched setChangeWatcher(ISlotChangeWatcher changeWatcher) {
        this.changeWatcher = changeWatcher;
        return this;
    }

    @Override
    public void onTake(Player player, ItemStack itemStack) {
        super.onTake(player, itemStack);
        pickupWatcher.onTake(getSlotIndex(), player);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        changeWatcher.onSlotChanged(container, getSlotIndex());
    }
}
