
package dragonshoard.forestry.factory.inventory;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.registries.ForgeRegistries;

import dragonshoard.forestry.core.fluids.FluidHelper;
import dragonshoard.forestry.core.inventory.InventoryAdapterTile;
import dragonshoard.forestry.factory.tiles.TileBottler;

public class InventoryBottler extends InventoryAdapterTile<TileBottler> {

    public static final short SLOT_INPUT_FULL_CONTAINER = 0;
    public static final short SLOT_INPUT_EMPTY_CONTAINER = 1;
    public static final short SLOT_EMPTYING_PROCESSING = 2;
    public static final short SLOT_FILLING_PROCESSING = 3;
    public static final short SLOT_OUTPUT_EMPTY_CONTAINER = 4;
    public static final short SLOT_OUTPUT_FULL_CONTAINER = 5;

    public InventoryBottler(TileBottler tileBottler) {
        super(tileBottler, 6, "Items");
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        if (slotIndex == SLOT_INPUT_EMPTY_CONTAINER) {
            return FluidHelper.isFillableContainerWithRoom(itemStack);
        }

        if (slotIndex == SLOT_INPUT_FULL_CONTAINER) {
            var fluidHandler = FluidUtil.getFluidHandler(itemStack).orElse(null);

            if (fluidHandler == null) {
                return false;
            }

            for (int tank = 0; tank < fluidHandler.getTanks(); tank++) {
                FluidStack fluid = fluidHandler.getFluidInTank(tank);

                if (!fluid.isEmpty()
                        && ForgeRegistries.FLUIDS.getKey(fluid.getFluid()) != null) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public boolean canExtractItem(
            int slotIndex,
            ItemStack itemStack,
            Direction side
    ) {
        return slotIndex == SLOT_OUTPUT_EMPTY_CONTAINER
                || slotIndex == SLOT_OUTPUT_FULL_CONTAINER;
    }
}
