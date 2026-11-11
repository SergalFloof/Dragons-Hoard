
package forestry.farming.triggers;

import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.item.ItemStack;

import forestry.api.farming.IFarmInventory;
import forestry.core.triggers.Trigger;
import forestry.core.utils.InventoryUtil;
import forestry.farming.tiles.TileFarmHatch;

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

        return InventoryUtil.getStacks(resourcesInventory)
                .stream()
                .mapToInt(ItemStack::getCount)
                .sum() < threshold;
    }
}
