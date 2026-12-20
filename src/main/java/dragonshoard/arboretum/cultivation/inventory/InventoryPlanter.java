
package dragonshoard.arboretum.cultivation.inventory;

import java.util.Stack;

import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.api.farming.IFarmLogic;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.core.fluids.FluidHelper;
import dragonshoard.arboretum.core.fluids.TankManager;
import dragonshoard.arboretum.core.inventory.InventoryAdapterRestricted;
import dragonshoard.arboretum.core.utils.InventoryUtil;
import dragonshoard.arboretum.core.utils.SlotUtil;
import dragonshoard.arboretum.cultivation.tiles.TilePlanter;
import dragonshoard.arboretum.farming.FarmHelper;
import dragonshoard.arboretum.farming.multiblock.IFarmInventoryInternal;
import dragonshoard.core.inventory.wrappers.InventoryMapper;
import dragonshoard.core.util.CoreInventoryUtil;

public class InventoryPlanter extends InventoryAdapterRestricted
implements IFarmInventoryInternal {

	public static final int SLOT_RESOURCES_1 = 0;
	public static final int SLOT_RESOURCES_COUNT = 4;

	public static final int SLOT_GERMLINGS_1 = 4;
	public static final int SLOT_GERMLINGS_COUNT = 4;

	public static final int SLOT_PRODUCTION_1 = 8;
	public static final int SLOT_PRODUCTION_COUNT = 4;

	public static final int SLOT_FERTILIZER = 12;
	public static final int SLOT_FERTILIZER_COUNT = 1;

	public static final int SLOT_CAN = 13;
	public static final int SLOT_CAN_COUNT = 1;

	public static final int SLOT_COUNT =
			SLOT_RESOURCES_COUNT
			+ SLOT_GERMLINGS_COUNT
			+ SLOT_PRODUCTION_COUNT
			+ SLOT_FERTILIZER_COUNT
			+ SLOT_CAN_COUNT;

	private static final int FERTILIZER_MODIFIER =
			ForestryAPI.activeMode.getIntegerSetting("farms.fertilizer.modifier");

	private final TilePlanter housing;

	private final Container resourcesInventory;
	private final Container germlingsInventory;
	private final Container productInventory;
	private final Container fertilizerInventory;

	public InventoryPlanter(TilePlanter housing) {
		super(SLOT_COUNT, "Items");

		this.housing = housing;

		this.resourcesInventory =
				new InventoryMapper(this, SLOT_RESOURCES_1, SLOT_RESOURCES_COUNT);

		this.germlingsInventory =
				new InventoryMapper(this, SLOT_GERMLINGS_1, SLOT_GERMLINGS_COUNT);

		this.productInventory =
				new InventoryMapper(this, SLOT_PRODUCTION_1, SLOT_PRODUCTION_COUNT);

		this.fertilizerInventory =
				new InventoryMapper(this, SLOT_FERTILIZER, SLOT_FERTILIZER_COUNT);
	}

	@Override
	public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
		if (SlotUtil.isSlotInRange(
				slotIndex, SLOT_FERTILIZER, SLOT_FERTILIZER_COUNT)) {
			return acceptsAsFertilizer(itemStack);

		} else if (SlotUtil.isSlotInRange(
				slotIndex, SLOT_GERMLINGS_1, SLOT_GERMLINGS_COUNT)) {
			return acceptsAsGermling(itemStack);

		} else if (SlotUtil.isSlotInRange(
				slotIndex, SLOT_RESOURCES_1, SLOT_RESOURCES_COUNT)) {
			return acceptsAsResource(itemStack);

		} else if (SlotUtil.isSlotInRange(
				slotIndex, SLOT_CAN, SLOT_CAN_COUNT)) {


			FluidStack fluid = FluidUtil.getFluidContained(itemStack).orElse(FluidStack.EMPTY);

			return !fluid.isEmpty()
					&& housing.getTankManager().canFillFluidType(fluid);

		}

		return false;
	}

	@Override
	public boolean canExtractItem(
			int slotIndex, ItemStack stack, Direction side) {

		return SlotUtil.isSlotInRange(
				slotIndex, SLOT_PRODUCTION_1, SLOT_PRODUCTION_COUNT);
	}

	@Override
	public boolean hasResources(NonNullList<ItemStack> resources) {
		return InventoryUtil.contains(resourcesInventory, resources);
	}

	@Override
	public void removeResources(NonNullList<ItemStack> resources) {
		InventoryUtil.removeSets(
				resourcesInventory,
				1,
				resources,
				null,
				false,
				true,
				false,
				true
				);
	}

	@Override
	public boolean acceptsAsGermling(ItemStack itemStack) {
		if (itemStack.isEmpty()) {
			return false;
		}

		IFarmLogic logic = housing.getFarmLogic();
		return logic.isAcceptedGermling(itemStack);
	}

	@Override
	public boolean acceptsAsResource(ItemStack itemStack) {
		if (itemStack.isEmpty()) {
			return false;
		}

		IFarmLogic logic = housing.getFarmLogic();
		return logic.isAcceptedResource(itemStack);
	}

	@Override
	public boolean acceptsAsFertilizer(ItemStack itemStack) {
		if (itemStack.isEmpty()) {
			return false;
		}

		return ForestryAPI.farmRegistry.getFertilizeValue(itemStack) > 0;
	}

	@Override
	public Container getProductInventory() {
		return productInventory;
	}

	@Override
	public Container getGermlingsInventory() {
		return germlingsInventory;
	}

	@Override
	public Container getResourcesInventory() {
		return resourcesInventory;
	}

	@Override
	public Container getFertilizerInventory() {
		return fertilizerInventory;
	}

	public void drainCan(TankManager tankManager) {
		FluidHelper.drainContainers(tankManager, this, SLOT_CAN);
	}

	public boolean plantGermling(
			IFarmable germling, Player player, BlockPos pos) {

		for (FarmDirection direction : FarmDirection.values()) {
			if (plantGermling(germling, player, pos, direction)) {
				return true;
			}
		}

		return false;
	}

	public boolean plantGermling(
			IFarmable germling,
			Player player,
			BlockPos pos,
			FarmDirection direction) {

		int index = FarmHelper.getReversedLayoutDirection(direction).ordinal();

		ItemStack germlingStack = germlingsInventory.getItem(index);

		if (germlingStack.isEmpty() || !germling.isGermling(germlingStack)) {
			return false;
		}

		if (germling.plantSaplingAt(
				player, germlingStack, player.level(), pos)) {

			germlingsInventory.removeItem(index, 1);
			return true;
		}

		return false;
	}

	public void addProduce(ItemStack produce) {
		int added = CoreInventoryUtil.addStack(productInventory, produce, true);
		produce.shrink(added);
	}

	public void stowHarvest(
			Iterable<ItemStack> harvested,
			Stack<ItemStack> pendingProduce) {

		for (ItemStack harvest : harvested) {
			int added = CoreInventoryUtil.addStack(productInventory, harvest, true);
			harvest.shrink(added);

			if (!harvest.isEmpty()) {
				pendingProduce.push(harvest);
			}
		}
	}

	public boolean tryAddPendingProduce(Stack<ItemStack> pendingProduce) {
		Container productInventory = getProductInventory();

		ItemStack next = pendingProduce.peek();

		boolean added = CoreInventoryUtil.tryAddStack(
				productInventory, next, true, true);

		if (added) {
			pendingProduce.pop();
		}

		return added;
	}

	@Override
	public int getFertilizerValue() {
		ItemStack fertilizerStack = getItem(SLOT_FERTILIZER);

		if (fertilizerStack.isEmpty()) {
			return 0;
		}

		int fertilizerValue =
				ForestryAPI.farmRegistry.getFertilizeValue(fertilizerStack);

		if (fertilizerValue > 0) {
			return fertilizerValue * FERTILIZER_MODIFIER;
		}

		return 0;
	}

	@Override
	public boolean useFertilizer() {
		ItemStack fertilizer = getItem(SLOT_FERTILIZER);

		if (acceptsAsFertilizer(fertilizer)) {
			removeItem(SLOT_FERTILIZER, 1);
			return true;
		}

		return false;
	}
}
