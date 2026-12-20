
package dragonshoard.arboretum.factory.triggers;

import dragonshoard.arboretum.core.tiles.TileEngine;
import dragonshoard.arboretum.core.tiles.TilePowered;
import dragonshoard.arboretum.core.triggers.Trigger;
import net.minecraft.world.level.block.entity.BlockEntity;

public class TriggerLowFuel extends Trigger {

    private final float threshold;

    public TriggerLowFuel(String uid, float threshold) {
        super(uid, "lowFuel", "low_fuel");
        this.threshold = threshold;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " < " + threshold * 100 + "%";
    }

    /**
     * Returns true when the given tile has less fuel than the threshold.
     */
    @Override
    public boolean isTriggerActive(BlockEntity tile) {
        if (tile instanceof TilePowered powered) {
            return !powered.hasFuelMin(threshold);
        }

        if (tile instanceof TileEngine engine) {
            return !engine.hasFuelMin(threshold);
        }

        return false;
    }
}
