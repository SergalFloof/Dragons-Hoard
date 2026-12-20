
package dragonshoard.arboretum.factory.inventory;

import dragonshoard.arboretum.api.fuels.FuelManager;
import dragonshoard.arboretum.core.inventory.InventoryAdapterTile;
import dragonshoard.arboretum.core.utils.SlotUtil;
import dragonshoard.arboretum.factory.recipes.MoistenerRecipeManager;
import dragonshoard.arboretum.factory.tiles.TileMoistener;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidUtil;

public class InventoryMoistener extends InventoryAdapterTile<TileMoistener> {

	public static final short SLOT_STASH_1 = 0;
	public static final short SLOT_STASH_COUNT = 6;
	public static final short SLOT_RESERVOIR_1 = 6;
	public static final short SLOT_RESERVOIR_COUNT = 3;
	public static final short SLOT_WORKING = 9;
	public static final short SLOT_PRODUCT = 10;
	public static final short SLOT_RESOURCE = 11;

	public InventoryMoistener(TileMoistener moistener) {
		super(moistener, 12, "Items");
	}

	@Override
	public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
		if (itemStack.isEmpty()) {
			return false;
		}

		if (slotIndex == SLOT_RESOURCE) {
			return MoistenerRecipeManager.isResource(itemStack);
		}

		if (SlotUtil.isSlotInRange(
				slotIndex,
				SLOT_STASH_1,
				SLOT_STASH_COUNT
		)) {
			return FuelManager.moistenerResource != null
					&& FuelManager.moistenerResource.containsKey(itemStack);
		}

		if (slotIndex == SLOT_PRODUCT) {
			return FluidUtil.getFluidContained(itemStack)
					.map(fluid -> tile.getTankManager().canFillFluidType(fluid))
					.orElse(false);
		}

		return false;
	}

	@Override
	public boolean canExtractItem(int slotIndex, ItemStack itemStack, Direction side) {
		if (slotIndex == SLOT_PRODUCT) {
			return true;
		}

		if (SlotUtil.isSlotInRange(
				slotIndex,
				SLOT_STASH_1,
				SLOT_STASH_COUNT + SLOT_RESERVOIR_COUNT
		)) {
			return FuelManager.moistenerResource == null
					|| !FuelManager.moistenerResource.containsKey(itemStack);
		}

		return false;
	}
}
