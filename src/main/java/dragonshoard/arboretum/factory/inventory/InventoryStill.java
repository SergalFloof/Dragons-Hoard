
package dragonshoard.arboretum.factory.inventory;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidUtil;
import dragonshoard.arboretum.core.inventory.InventoryAdapterTile;
import dragonshoard.arboretum.factory.tiles.TileStill;
import dragonshoard.core.util.CoreFluidUtil;

public class InventoryStill extends InventoryAdapterTile<TileStill> {

    public static final short SLOT_PRODUCT = 0;
    public static final short SLOT_RESOURCE = 1;
    public static final short SLOT_CAN = 2;

    public InventoryStill(TileStill still) {
        super(still, 3, "Items");
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        if (slotIndex == SLOT_RESOURCE) {
            return CoreFluidUtil.isFillableEmptyContainer(itemStack);
        } else if (slotIndex == SLOT_CAN) {
            return FluidUtil.getFluidContained(itemStack)
                    .map(fluid -> tile.getTankManager().canFillFluidType(fluid))
                    .orElse(false);
        }

        return false;
    }

    @Override
    public boolean canExtractItem(
            int slotIndex,
            ItemStack itemStack,
            Direction side
    ) {
        return slotIndex == SLOT_PRODUCT;
    }
}
