
package dragonshoard.arboretum.farming.triggers;

import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import dragonshoard.arboretum.core.triggers.Trigger;
import dragonshoard.arboretum.farming.tiles.TileFarmHatch;
import dragonshoard.core.util.CoreInventoryUtil;

public class TriggerLowGermlings extends Trigger {

    private final float threshold;

    public TriggerLowGermlings(String tag, float threshold) {
        super(tag, "lowGermlings", "low_germlings");
        this.threshold = threshold;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " < " + threshold * 100 + "%";
    }

    @Override
    public boolean isTriggerActive(BlockEntity blockEntity) {
        if (!(blockEntity instanceof TileFarmHatch tileHatch)) {
            return false;
        }

        var controller = tileHatch.getMultiblockLogic().getController();

        if (controller == null) {
            return false;
        }

        Container germlingsInventory = controller
                .getFarmInventory()
                .getGermlingsInventory();

        return !CoreInventoryUtil.containsPercent(germlingsInventory, threshold);
    }
}
