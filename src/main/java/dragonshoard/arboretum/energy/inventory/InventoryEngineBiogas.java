package dragonshoard.arboretum.energy.inventory;

import dragonshoard.arboretum.core.inventory.InventoryAdapterTile;
import dragonshoard.arboretum.energy.tiles.TileEngineBiogas;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

public class InventoryEngineBiogas extends InventoryAdapterTile<TileEngineBiogas> {

    public static final short SLOT_CAN = 0;

    public InventoryEngineBiogas(TileEngineBiogas engineBronze) {
        super(engineBronze, 1, "Items");
    }

    @Override
    public boolean canExtractItem(int slotIndex, ItemStack stack, Direction side) {
        return true;
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        if (slotIndex == SLOT_CAN) {
            FluidStack fluid = FluidUtil.getFluidContained(itemStack)
                    .orElse(FluidStack.EMPTY);

            if (!fluid.isEmpty()) {
                return tile.getTankManager().canFillFluidType(fluid);
            }
        }

        return false;
    }
}