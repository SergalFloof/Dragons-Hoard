package dragonshoard.forestry.factory.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Direction;

import net.minecraftforge.fluids.FluidStack;
import dragonshoard.core.util.CoreFluidUtil;
import dragonshoard.core.util.CoreInventoryUtil;
import dragonshoard.forestry.core.fluids.FluidHelper;
import dragonshoard.forestry.core.fluids.TankManager;
import dragonshoard.forestry.core.inventory.InventoryAdapterTile;
import dragonshoard.forestry.core.inventory.wrappers.InventoryMapper;
import dragonshoard.forestry.core.utils.InventoryUtil;
import dragonshoard.forestry.factory.recipes.SqueezerRecipeManager;
import dragonshoard.forestry.factory.tiles.TileSqueezer;

public class InventorySqueezer extends InventoryAdapterTile<TileSqueezer> {
	public static final short SLOT_RESOURCE_1 = 0;
	public static final short SLOTS_RESOURCE_COUNT = 9;
	public static final short SLOT_REMNANT = 9;
	public static final short SLOT_REMNANT_COUNT = 1;
	public static final short SLOT_CAN_INPUT = 10;
	public static final short SLOT_CAN_OUTPUT = 11;

	public InventorySqueezer(TileSqueezer squeezer) {
		super(squeezer, 12, "Items");
	}

	@Override
	public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
		if (slotIndex == SLOT_CAN_INPUT) {
			return CoreFluidUtil.isFillableEmptyContainer(itemStack);
		}

		if (slotIndex >= SLOT_RESOURCE_1 && slotIndex < SLOT_RESOURCE_1 + SLOTS_RESOURCE_COUNT) {
			if (CoreFluidUtil.isFillableEmptyContainer(itemStack)) {
				return false;
			}

			return SqueezerRecipeManager.canUse(itemStack);
		}

		return false;
	}

	@Override
	public boolean canExtractItem(int slotIndex, ItemStack itemStack, Direction side) {
		return slotIndex == SLOT_REMNANT || slotIndex == SLOT_CAN_OUTPUT;
	}

	public boolean hasResources() {
		return !CoreInventoryUtil.isEmpty(this, SLOT_RESOURCE_1, SLOTS_RESOURCE_COUNT);
	}

	public NonNullList<ItemStack> getResources() {
		return CoreInventoryUtil.getStacks(this, SLOT_RESOURCE_1, SLOTS_RESOURCE_COUNT);
	}

	public boolean removeResources(NonNullList<ItemStack> stacks) {
	    Container inventory = new InventoryMapper(
	            this,
	            SLOT_RESOURCE_1,
	            SLOTS_RESOURCE_COUNT
	    );

	    return InventoryUtil.removeSets(
	            inventory,
	            1,
	            stacks,
	            null,
	            false,
	            true,
	            false,
	            true
	    );
	}

	public boolean addRemnant(ItemStack remnant, boolean doAdd) {
		return CoreInventoryUtil.tryAddStack(this, remnant, SLOT_REMNANT, SLOT_REMNANT_COUNT, true, doAdd);
	}

	public void fillContainers(FluidStack fluidStack, TankManager tankManager) {
		if (getStackInSlot(SLOT_CAN_INPUT).isEmpty()) {
			return;
		}
		FluidHelper.fillContainers(tankManager, this, SLOT_CAN_INPUT, SLOT_CAN_OUTPUT, fluidStack.getFluid(), true);
	}
}
