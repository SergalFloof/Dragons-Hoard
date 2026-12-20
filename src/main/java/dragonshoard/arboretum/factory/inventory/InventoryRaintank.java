
package dragonshoard.arboretum.factory.inventory;

import dragonshoard.arboretum.core.inventory.InventoryAdapterTile;
import dragonshoard.arboretum.factory.tiles.TileRaintank;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class InventoryRaintank extends InventoryAdapterTile<TileRaintank> {

	public static final short SLOT_RESOURCE = 0;
	public static final short SLOT_PRODUCT = 1;

	public InventoryRaintank(TileRaintank raintank) {
		super(raintank, 3, "Items");
	}

	@Override
	public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
		if (slotIndex == SLOT_RESOURCE) {
			return FluidUtil.getFluidHandler(itemStack)
					.map(fluidHandler -> fluidHandler.fill(
							new FluidStack(Fluids.WATER, Integer.MAX_VALUE),
							IFluidHandler.FluidAction.SIMULATE
					) > 0)
					.orElse(false);
		}

		return false;
	}

	@Override
	public boolean canExtractItem(int slotIndex, ItemStack itemStack, Direction side) {
		return slotIndex == SLOT_PRODUCT;
	}
}
