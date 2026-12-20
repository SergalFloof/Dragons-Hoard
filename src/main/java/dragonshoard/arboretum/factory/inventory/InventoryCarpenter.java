
package dragonshoard.arboretum.factory.inventory;

import dragonshoard.arboretum.core.inventory.InventoryAdapterTile;
import dragonshoard.arboretum.core.utils.SlotUtil;
import dragonshoard.arboretum.factory.recipes.CarpenterRecipeManager;
import dragonshoard.arboretum.factory.tiles.TileCarpenter;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

public class InventoryCarpenter extends InventoryAdapterTile<TileCarpenter> {

    public static final int SLOT_BOX = 9;
    public static final int SLOT_PRODUCT = 10;
    public static final int SLOT_PRODUCT_COUNT = 1;
    public static final int SLOT_CAN_INPUT = 11;
    public static final int SLOT_INVENTORY_1 = 12;
    public static final int SLOT_INVENTORY_COUNT = 18;

    public InventoryCarpenter(TileCarpenter carpenter) {
        super(carpenter, 30, "Items");
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        if (slotIndex == SLOT_CAN_INPUT) {
            var fluidHandler = FluidUtil.getFluidHandler(itemStack).orElse(null);

            if (fluidHandler == null) {
                return false;
            }

            for (int tank = 0; tank < fluidHandler.getTanks(); tank++) {
                FluidStack fluid = fluidHandler.getFluidInTank(tank);

                if (!fluid.isEmpty()
                        && tile.getTankManager().canFillFluidType(fluid)) {
                    return true;
                }
            }

            return false;
        }

        if (slotIndex == SLOT_BOX) {
            return CarpenterRecipeManager.isBox(itemStack);
        }

        if (canSlotAccept(SLOT_CAN_INPUT, itemStack)
                || canSlotAccept(SLOT_BOX, itemStack)) {
            return false;
        }

        return SlotUtil.isSlotInRange(
                slotIndex,
                SLOT_INVENTORY_1,
                SLOT_INVENTORY_COUNT
        );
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
