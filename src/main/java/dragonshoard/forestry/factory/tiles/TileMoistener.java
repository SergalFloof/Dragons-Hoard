
package dragonshoard.forestry.factory.tiles;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import dragonshoard.forestry.api.core.IErrorLogic;
import dragonshoard.forestry.api.fuels.FuelManager;
import dragonshoard.forestry.api.fuels.MoistenerFuel;
import dragonshoard.forestry.api.recipes.IMoistenerRecipe;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.errors.EnumErrorCode;
import dragonshoard.forestry.core.fluids.FilteredTank;
import dragonshoard.forestry.core.fluids.FluidHelper;
import dragonshoard.forestry.core.fluids.TankManager;
import dragonshoard.forestry.core.inventory.IInventoryAdapter;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.render.TankRenderInfo;
import dragonshoard.forestry.core.tiles.ILiquidTankTile;
import dragonshoard.forestry.core.tiles.IRenderableTile;
import dragonshoard.forestry.core.tiles.TileBase;
import dragonshoard.forestry.core.utils.InventoryUtil;
import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.factory.gui.ContainerMoistener;
import dragonshoard.forestry.factory.gui.GuiMoistener;
import dragonshoard.forestry.factory.inventory.InventoryMoistener;
import dragonshoard.forestry.factory.recipes.MoistenerRecipeManager;

public class TileMoistener extends TileBase
		implements ILiquidTankTile, IRenderableTile {

	private final FilteredTank resourceTank;
	private final TankManager tankManager;
	private final LazyOptional<IFluidHandler> fluidHandler;

	@Nullable
	private IMoistenerRecipe currentRecipe;

	private int burnTime;
	private int totalTime;
	private int productionTime;
	private int timePerItem;

	private ItemStack currentProduct = ItemStack.EMPTY;
	private ItemStack pendingProduct = ItemStack.EMPTY;

	public TileMoistener(
			BlockEntityType<?> type,
			BlockPos pos,
			BlockState state
	) {
		super(type, pos, state);

		setInternalInventory(new InventoryMoistener(this));

		resourceTank = new FilteredTank(Constants.PROCESSOR_TANK_CAPACITY)
				.setFilters(Fluids.WATER);

		tankManager = new TankManager(this, resourceTank);
		fluidHandler = LazyOptional.of(() -> tankManager);
	}

	/* Loading and saving */

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);

		tag.putInt("BurnTime", burnTime);
		tag.putInt("TotalTime", totalTime);
		tag.putInt("ProductionTime", productionTime);
		tag.putInt("TimePerItem", timePerItem);

		tankManager.writeToNBT(tag);

		if (!pendingProduct.isEmpty()) {
			tag.put("PendingProduct", pendingProduct.save(new CompoundTag()));
		}

		if (!currentProduct.isEmpty()) {
			tag.put("CurrentProduct", currentProduct.save(new CompoundTag()));
		}
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);

		burnTime = tag.getInt("BurnTime");
		totalTime = tag.getInt("TotalTime");
		productionTime = tag.getInt("ProductionTime");
		timePerItem = tag.getInt("TimePerItem");

		tankManager.readFromNBT(tag);

		pendingProduct = tag.contains("PendingProduct", CompoundTag.TAG_COMPOUND)
				? ItemStack.of(tag.getCompound("PendingProduct"))
				: ItemStack.EMPTY;

		currentProduct = tag.contains("CurrentProduct", CompoundTag.TAG_COMPOUND)
				? ItemStack.of(tag.getCompound("CurrentProduct"))
				: ItemStack.EMPTY;

		checkRecipe();
	}

	@Override
	public void writeData(PacketBufferForestry data) {
		super.writeData(data);
		tankManager.writeData(data);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void readData(PacketBufferForestry data) {
		super.readData(data);
		tankManager.readData(data);
	}

	/* Updating */

	@Override
	protected void updateServerSide() {
		if (level == null) {
			return;
		}

		if (updateOnInterval(20)) {
			FluidHelper.drainContainers(
					tankManager,
					this,
					InventoryMoistener.SLOT_PRODUCT
			);
		}

		int lightValue = level.getMaxLocalRawBrightness(getBlockPos().above());

		IErrorLogic errorLogic = getErrorLogic();

		// The moistener does not work in bright light.
		boolean gloomy = lightValue <= 11;
		if (errorLogic.setCondition(!gloomy, EnumErrorCode.NOT_DARK)) {
			return;
		}

		// The darker the surroundings, the faster the machine works.
		int speed;

		if (lightValue >= 9) {
			speed = 1;
		} else if (lightValue >= 7) {
			speed = 2;
		} else if (lightValue >= 5) {
			speed = 3;
		} else {
			speed = 4;
		}

		// Continue an existing process.
		if (burnTime > 0 && pendingProduct.isEmpty()) {
			boolean hasLiquid = resourceTank.getFluidAmount() > 0;

			if (errorLogic.setCondition(
					!hasLiquid,
					EnumErrorCode.NO_RESOURCE_LIQUID
			)) {
				return;
			}

			checkRecipe();

			if (currentRecipe == null) {
				return;
			}

			resourceTank.drain(
					1,
					IFluidHandler.FluidAction.EXECUTE
			);

			burnTime -= speed;
			productionTime -= speed;

			if (productionTime <= 0) {
				pendingProduct = currentProduct.copy();

				removeItem(InventoryMoistener.SLOT_RESOURCE, 1);

				resetRecipe();
				tryAddPending();
			}
		} else if (!pendingProduct.isEmpty()) {
			tryAddPending();
		} else {
			// Try to start another process.
			if (rotateWorkingSlot()) {
				checkRecipe();

				ItemStack workingStack = getItem(
						InventoryMoistener.SLOT_WORKING
				);

				if (workingStack.isEmpty()) {
					return;
				}

				MoistenerFuel fuel =
						FuelManager.moistenerResource.get(workingStack);

				if (fuel != null) {
					burnTime = totalTime = fuel.getMoistenerValue();
				}
			} else {
				rotateReservoir();
			}
		}

		errorLogic.setCondition(
				currentRecipe == null,
				EnumErrorCode.NO_RECIPE
		);
	}

	private boolean tryAddPending() {
		if (pendingProduct.isEmpty()) {
			return false;
		}

		boolean added = InventoryUtil.tryAddStack(
				this,
				pendingProduct,
				InventoryMoistener.SLOT_PRODUCT,
				1,
				true
		);

		getErrorLogic().setCondition(
				!added,
				EnumErrorCode.NO_SPACE_INVENTORY
		);

		if (added) {
			pendingProduct = ItemStack.EMPTY;
		}

		return added;
	}

	/* Recipe handling */

	public void checkRecipe() {
		IMoistenerRecipe sameRecipe =
				MoistenerRecipeManager.findMatchingRecipe(
						getItem(InventoryMoistener.SLOT_RESOURCE)
				);

		if (currentRecipe != sameRecipe) {
			currentRecipe = sameRecipe;
			resetRecipe();
		}

		getErrorLogic().setCondition(
				currentRecipe == null,
				EnumErrorCode.NO_RECIPE
		);
	}

	private void resetRecipe() {
		if (currentRecipe == null) {
			currentProduct = ItemStack.EMPTY;
			productionTime = 0;
			timePerItem = 0;
		} else {
			currentProduct = currentRecipe.getProduct();
			productionTime = currentRecipe.getTimePerItem();
			timePerItem = currentRecipe.getTimePerItem();
		}
	}

	/* Inventory rotation */

	private int getFreeSlot(
			ItemStack deposit,
			int startSlot,
			int endSlot,
			boolean emptyOnly
	) {
		int slot = -1;

		for (int i = startSlot; i < endSlot; i++) {
			ItemStack slotStack = getItem(i);

			if (slotStack.isEmpty()) {
				if (slot < 0) {
					slot = i;
				}
				continue;
			}

			if (emptyOnly) {
				continue;
			}

			if (!ItemStack.isSameItem(slotStack, deposit)
					|| slotStack.getCount() >= slotStack.getMaxStackSize()) {
				continue;
			}

			slot = i;
		}

		return slot;
	}

	private int getFreeStashSlot(ItemStack deposit, boolean emptyOnly) {
		return getFreeSlot(
				deposit,
				InventoryMoistener.SLOT_STASH_1,
				InventoryMoistener.SLOT_RESERVOIR_1,
				emptyOnly
		);
	}

	private int getFreeReservoirSlot(ItemStack deposit) {
		return getFreeSlot(
				deposit,
				InventoryMoistener.SLOT_RESERVOIR_1,
				InventoryMoistener.SLOT_RESERVOIR_1
						+ InventoryMoistener.SLOT_RESERVOIR_COUNT,
				false
		);
	}

	private int getNextResourceSlot(int startSlot, int endSlot) {
		int stage = -1;
		int resourceSlot = -1;

		IInventoryAdapter inventory = getInternalInventory();

		for (int i = startSlot; i < endSlot; i++) {
			ItemStack slotStack = inventory.getItem(i);;

			if (slotStack.isEmpty()) {
				continue;
			}

			MoistenerFuel fuel =
					FuelManager.moistenerResource.get(slotStack);

			if (fuel == null) {
				continue;
			}

			if (stage < 0 || fuel.getStage() < stage) {
				stage = fuel.getStage();
				resourceSlot = i;
			}
		}

		return resourceSlot;
	}

	private boolean rotateWorkingSlot() {
		IErrorLogic errorLogic = getErrorLogic();

		ItemStack workingStack = getItem(
				InventoryMoistener.SLOT_WORKING
		);

		// Move the previous working item into the reservoir.
		if (!workingStack.isEmpty()) {
			ItemStack deposit;

			MoistenerFuel fuel =
					FuelManager.moistenerResource.get(workingStack);

			if (fuel != null) {
				deposit = fuel.getProduct().copy();
			} else {
				deposit = workingStack.copy();
			}

			int targetSlot = getFreeReservoirSlot(deposit);

			if (errorLogic.setCondition(
					targetSlot < 0,
					EnumErrorCode.NO_SPACE_INVENTORY
			)) {
				return false;
			}

			ItemStack targetStack = getItem(targetSlot);

			if (targetStack.isEmpty()) {
				setItem(targetSlot, deposit);
			} else {
				targetStack.grow(1);
				setChanged();
			}

			removeItem(InventoryMoistener.SLOT_WORKING, 1);
		}

		if (!getItem(InventoryMoistener.SLOT_WORKING).isEmpty()) {
			return true;
		}

		// Find the next resource to process.
		int resourceSlot = getNextResourceSlot(
				InventoryMoistener.SLOT_RESERVOIR_1,
				InventoryMoistener.SLOT_RESERVOIR_1
						+ InventoryMoistener.SLOT_RESERVOIR_COUNT
		);

		if (errorLogic.setCondition(
				resourceSlot < 0,
				EnumErrorCode.NO_RESOURCE
		)) {
			return false;
		}

		setItem(
				InventoryMoistener.SLOT_WORKING,
				removeItem(resourceSlot, 1)
		);

		return true;
	}

	private void rotateReservoir() {
		List<Integer> slotsToShift = new ArrayList<>();

		for (int i = InventoryMoistener.SLOT_RESERVOIR_1;
				i < InventoryMoistener.SLOT_RESERVOIR_1
						+ InventoryMoistener.SLOT_RESERVOIR_COUNT;
				i++) {

			ItemStack stack = getItem(i);

			if (stack.isEmpty()) {
				continue;
			}

			if (!FuelManager.moistenerResource.containsKey(stack)) {
				slotsToShift.add(i);
			}
		}

		// Move consumed items back into the stash.
		int shiftedSlots = 0;

		for (int slot : slotsToShift) {
			ItemStack slotStack = getItem(slot);
			int targetSlot = getFreeStashSlot(slotStack, true);

			if (targetSlot < 0) {
				continue;
			}

			setItem(targetSlot, slotStack);
			setItem(slot, ItemStack.EMPTY);
			shiftedSlots++;
		}

		// Refill the reservoir from the stash.
		int slotsToFill = !slotsToShift.isEmpty() ? shiftedSlots : 2;

		for (int i = 0; i < slotsToFill; i++) {
			int resourceSlot = getNextResourceSlot(
					InventoryMoistener.SLOT_STASH_1,
					InventoryMoistener.SLOT_RESERVOIR_1
			);

			if (resourceSlot < 0) {
				break;
			}

			ItemStack resourceStack = getItem(resourceSlot);
			int targetSlot = getFreeReservoirSlot(resourceStack);

			if (targetSlot < 0) {
				break;
			}

			ItemStack targetStack = getItem(targetSlot);

			if (targetStack.isEmpty()) {
				setItem(targetSlot, resourceStack);
				setItem(resourceSlot, ItemStack.EMPTY);
			} else {
				ItemStackUtil.mergeStacks(resourceStack, targetStack);
				setChanged();
			}
		}
	}

	/* Machine status */

	public boolean isWorking() {
		return burnTime > 0 && resourceTank.getFluidAmount() > 0;
	}

	public boolean hasFuelMin(float percentage) {
		int max = 0;
		int available = 0;

		IInventoryAdapter inventory = getInternalInventory();

		for (int i = InventoryMoistener.SLOT_STASH_1;
				i < InventoryMoistener.SLOT_RESERVOIR_1;
				i++) {

			ItemStack stack = inventory.getItem(i);

			if (stack.isEmpty()) {
				max += 64;
				continue;
			}

			MoistenerFuel fuel =
					FuelManager.moistenerResource.get(stack);

			if (fuel != null
					&& ItemStack.isSameItem(fuel.getItem(), stack)) {
				max += 64;
				available += stack.getCount();
			}
		}

		return max > 0 && (float) available / (float) max > percentage;
	}

	public boolean hasResourcesMin(float percentage) {
		IInventoryAdapter inventory = getInternalInventory();

		ItemStack stack = inventory.getItem(InventoryMoistener.SLOT_RESOURCE);

		if (stack.isEmpty()) {
			return false;
		}

		return (float) stack.getCount()
				/ (float) stack.getMaxStackSize() > percentage;
	}

	public boolean isProducing() {
		return productionTime > 0;
	}

	public int getProductionProgressScaled(int scale) {
		if (timePerItem == 0) {
			return 0;
		}

		return productionTime * scale / timePerItem;
	}

	public int getConsumptionProgressScaled(int scale) {
		if (totalTime == 0) {
			return 0;
		}

		return burnTime * scale / totalTime;
	}

	public int getResourceScaled(int scale) {
		return resourceTank.getFluidAmount()
				* scale / Constants.PROCESSOR_TANK_CAPACITY;
	}

	/* GUI synchronization */

	public int getBurnTimeForSync() {
		return burnTime;
	}

	public void setBurnTimeFromSync(int value) {
		burnTime = value;
	}

	public int getTotalTimeForSync() {
		return totalTime;
	}

	public void setTotalTimeFromSync(int value) {
		totalTime = value;
	}

	public int getProductionTimeForSync() {
		return productionTime;
	}

	public void setProductionTimeFromSync(int value) {
		productionTime = value;
	}

	public int getTimePerItemForSync() {
		return timePerItem;
	}

	public void setTimePerItemFromSync(int value) {
		timePerItem = value;
	}

	/* Tank rendering and access */

	@Override
	public TankRenderInfo getResourceTankInfo() {
		return new TankRenderInfo(resourceTank);
	}

	@Override
	public TankRenderInfo getProductTankInfo() {
		return TankRenderInfo.EMPTY;
	}

	@Override
	public TankManager getTankManager() {
		return tankManager;
	}

	/* GUI */

	@Override
	@OnlyIn(Dist.CLIENT)
	public GuiMoistener getGui(Player player, int containerId) {
		if (!(player instanceof net.minecraft.server.level.ServerPlayer)) {
			return null;
		}

		return new GuiMoistener(
				containerId,
				((net.minecraft.server.level.ServerPlayer) player).getInventory(),
				this
		);
	}

	@Override
	public AbstractContainerMenu getContainer(Player player, int containerId) {
		return new ContainerMoistener(
				containerId,
				player.getInventory(),
				this
		);
	}

	/* Fluid capability */

	@Override
	public <T> LazyOptional<T> getCapability(
			Capability<T> capability,
			@Nullable Direction side
	) {
		if (capability == ForgeCapabilities.FLUID_HANDLER) {
			return fluidHandler.cast();
		}

		return super.getCapability(capability, side);
	}

	@Override
	public void invalidateCaps() {
		super.invalidateCaps();
		fluidHandler.invalidate();
	}
}
