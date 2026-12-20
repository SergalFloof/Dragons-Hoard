
package dragonshoard.arboretum.farming.triggers;

import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.api.farming.IFarmInventory;
import dragonshoard.arboretum.core.triggers.Trigger;
import dragonshoard.arboretum.farming.tiles.TileFarmHatch;
import dragonshoard.core.util.CoreInventoryUtil;

public class TriggerLowSoil extends Trigger {

    private final int threshold;

    public TriggerLowSoil(int threshold) {
        super("lowSoil." + threshold, "lowSoil", "low_soil");
        this.threshold = threshold;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " < " + threshold;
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

        IFarmInventory farmInventory = controller.getFarmInventory();
        Container resourcesInventory = farmInventory.getResourcesInventory();

        return CoreInventoryUtil.getStacks(resourcesInventory)
                .stream()
                .mapToInt(ItemStack::getCount)
                .sum() < threshold;
    }
}
