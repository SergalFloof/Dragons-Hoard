
package dragonshoard.forestry.core.inventory.watchers;

import net.minecraft.world.Container;

public class FakeSlotChangeWatcher implements ISlotChangeWatcher {

    public static final FakeSlotChangeWatcher instance =
            new FakeSlotChangeWatcher();

    private FakeSlotChangeWatcher() {
    }

    @Override
    public void onSlotChanged(Container inventory, int slot) {
        // Intentionally empty: this watcher ignores slot changes.
    }
}
