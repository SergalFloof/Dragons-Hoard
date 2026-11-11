
package dragonshoard.forestry.factory.inventory;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidUtil;

import dragonshoard.forestry.api.fuels.FuelManager;
import dragonshoard.forestry.core.fluids.FluidHelper;
import dragonshoard.forestry.core.inventory.InventoryAdapterTile;
import dragonshoard.forestry.factory.recipes.FermenterRecipeManager;
import dragonshoard.forestry.factory.tiles.TileFermenter;

public class InventoryFermenter extends InventoryAdapterTile<TileFermenter> {

	public static final short SLOT_RESOURCE = 0;
	public static final short SLOT_FUEL = 1;
	public static final short SLOT_CAN_OUTPUT = 2;
	public static final short SLOT_CAN_INPUT = 3;
	public static final short SLOT_INPUT = 4;

	public InventoryFermenter(TileFermenter fermenter) {
		super(fermenter, 5, "Items");
	}

	@Override
	public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
		if (itemStack.isEmpty()) {
			return false;
		}

		if (slotIndex == SLOT_RESOURCE) {
			return FermenterRecipeManager.isResource(itemStack);

		} else if (slotIndex == SLOT_INPUT) {
			return FluidUtil.getFluidContained(itemStack)
					.map(fluid -> tile.getTankManager().canFillFluidType(fluid))
					.orElse(false);

		} else if (slotIndex == SLOT_CAN_INPUT) {
			return FluidHelper.isFillableContainerWithRoom(itemStack);

		} else if (slotIndex == SLOT_FUEL) {
			return FuelManager.fermenterFuel != null
					&& FuelManager.fermenterFuel.containsKey(itemStack);
		}

		return false;
	}

	@Override
	public boolean canExtractItem(int slotIndex, ItemStack itemStack, Direction side) {
		return slotIndex == SLOT_CAN_OUTPUT;
	}
}
