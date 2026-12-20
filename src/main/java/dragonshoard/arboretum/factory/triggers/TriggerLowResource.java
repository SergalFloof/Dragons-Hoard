
package dragonshoard.arboretum.factory.triggers;

import dragonshoard.arboretum.core.tiles.TilePowered;
import dragonshoard.arboretum.core.triggers.Trigger;
import net.minecraft.world.level.block.entity.BlockEntity;

public class TriggerLowResource extends Trigger {

    private final float threshold;

    public TriggerLowResource(String tag, float threshold) {
        super(tag, "lowResources", "low_resources");
        this.threshold = threshold;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " < " + threshold * 100 + "%";
    }

    /**
     * Returns true when the powered tile has fewer resources than the threshold.
     */
    @Override
    public boolean isTriggerActive(BlockEntity tile) {
        if (!(tile instanceof TilePowered powered)) {
            return false;
        }

        return !powered.hasResourcesMin(threshold);
    }
}
