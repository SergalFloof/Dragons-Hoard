
package dragonshoard.forestry.core.inventory.watchers;

import net.minecraft.world.entity.player.Player;

public class FakeSlotPickupWatcher implements ISlotPickupWatcher {

    public static final FakeSlotPickupWatcher instance =
            new FakeSlotPickupWatcher();

    private FakeSlotPickupWatcher() {
    }

    @Override
    public void onTake(int slotIndex, Player player) {
        // Intentionally empty: this watcher ignores slot pickups.
    }
}
