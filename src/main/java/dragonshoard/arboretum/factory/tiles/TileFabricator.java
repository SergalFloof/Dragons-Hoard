
package dragonshoard.arboretum.factory.tiles;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.recipes.IFabricatorRecipe;
import dragonshoard.arboretum.api.recipes.IFabricatorSmeltingRecipe;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.fluids.FilteredTank;
import dragonshoard.arboretum.core.fluids.TankManager;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.arboretum.core.inventory.InventoryAdapter;
import dragonshoard.arboretum.core.inventory.InventoryGhostCrafting;
import dragonshoard.arboretum.core.items.ICraftingPlan;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.recipes.RecipePair;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import dragonshoard.arboretum.core.tiles.TilePowered;
import dragonshoard.arboretum.core.utils.InventoryUtil;
import dragonshoard.arboretum.factory.gui.ContainerFabricator;
import dragonshoard.arboretum.factory.gui.GuiFabricator;
import dragonshoard.arboretum.factory.inventory.InventoryFabricator;
import dragonshoard.arboretum.factory.recipes.FabricatorRecipeManager;
import dragonshoard.arboretum.factory.recipes.FabricatorSmeltingRecipeManager;
import dragonshoard.arboretum.worktable.inventory.InventoryCraftingForestry;
import dragonshoard.core.inventory.wrappers.InventoryMapper;
import dragonshoard.core.util.CoreInventoryUtil;

public class TileFabricator extends TilePowered implements ILiquidTankTile {

	private static final int MAX_HEAT = 5000;

	private final InventoryGhostCrafting<TileFabricator> craftingInventory;
	private final TankManager tankManager;
	private final FilteredTank moltenTank;

	private int heat;
	private int meltingPoint;

	private final LazyOptional<IFluidHandler> fluidHandler;


	public TileFabricator(
			BlockEntityType<?> type,
			BlockPos pos,
			BlockState state
	) {
		super(type, pos, state, 1100, 3300);

		setEnergyPerWorkCycle(200);

		craftingInventory = new InventoryGhostCrafting<>(
				this,
				InventoryGhostCrafting.SLOT_CRAFTING_COUNT
		);

		setInternalInventory(new InventoryFabricator(this));

		moltenTank = new FilteredTank(8 * 1000, false, false)
		        .setFilters(FabricatorSmeltingRecipeManager.getRecipeFluids());

		tankManager = new TankManager(this, moltenTank);
		fluidHandler = LazyOptional.of(() -> tankManager);
	}

	/* SAVING & LOADING */

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);

		tag.putInt("Heat", heat);
		tankManager.writeToNBT(tag);
		craftingInventory.writeToNBT(tag);
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);

		heat = tag.getInt("Heat");
		tankManager.readFromNBT(tag);
		craftingInventory.readFromNBT(tag);
	}

	@Override
	public void writeData(PacketBufferForestry data) {
		super.writeData(data);
		tankManager.writeData(data);
	}

	@Override
	public void readData(PacketBufferForestry data) {
		super.readData(data);
		tankManager.readData(data);
	}

	/* UPDATING */

	@Override
	protected void updateServerSide() {
		super.updateServerSide();

		if (!moltenTank.isFull()) {
			trySmelting();
		}

		if (!moltenTank.isEmpty() && heat < getMeltingPoint() - 100) {
			moltenTank.drain(
					5,
					IFluidHandler.FluidAction.EXECUTE
			);
		}

		if (heat > 2500) {
			heat -= 2;
		} else if (heat > 0) {
			heat--;
		}
	}

	private void trySmelting() {
		IInventoryAdapter inventory = getInternalInventory();

		ItemStack smeltResource =
				inventory.getItem(InventoryFabricator.SLOT_METAL);

		if (smeltResource.isEmpty()) {
			return;
		}

		IFabricatorSmeltingRecipe smelt =
				FabricatorSmeltingRecipeManager.findMatchingSmelting(smeltResource);

		if (smelt == null || smelt.getMeltingPoint() > heat) {
			return;
		}

		FluidStack smeltFluid = smelt.getProduct();

		if (moltenTank.fillInternal(
				smeltFluid,
				IFluidHandler.FluidAction.SIMULATE
		) == smeltFluid.getAmount()) {
			removeItem(InventoryFabricator.SLOT_METAL, 1);

			moltenTank.fillInternal(
					smeltFluid,
					IFluidHandler.FluidAction.EXECUTE
			);

			meltingPoint = smelt.getMeltingPoint();
		}
	}

	@Override
	protected boolean workCycle() {
		heat = Math.min(heat + 100, MAX_HEAT);
		craftResult();
		return true;
	}

	@Nullable
	private RecipePair<IFabricatorRecipe> getRecipe() {
		ItemStack plan =
				getInternalInventory().getItem(InventoryFabricator.SLOT_PLAN);

		FluidStack liquid = moltenTank.getFluid();

		/*
		 * FabricatorRecipeManager.findMatchingRecipe currently accepts
		 * InventoryCraftingForestry, whereas this tile uses
		 * InventoryGhostCrafting. That API mismatch must be resolved in
		 * the recipe manager or crafting inventory before this call can
		 * compile against the current branch.
		 */
		RecipePair<IFabricatorRecipe> recipePair =
		        FabricatorRecipeManager.findMatchingRecipe(
		                plan,
		                createRecipeGrid()
		        );

		if (recipePair == null || recipePair.isEmpty()) {
			return null;
		}

		IFabricatorRecipe recipe = recipePair.getRecipe();

		if (liquid == null || liquid.isEmpty()
				|| !liquid.containsFluid(recipe.getLiquid())) {
			return null;
		}

		return recipePair;
	}

	public ItemStack getResult(
			RecipePair<IFabricatorRecipe> recipePair
	) {
		if (recipePair == null || recipePair.getRecipe() == null) {
			return ItemStack.EMPTY;
		}

		return recipePair.getRecipe().getRecipeOutput().copy();
	}

	/* CRAFTING */

	private void craftResult() {
		RecipePair<IFabricatorRecipe> recipePair = getRecipe();

		if (recipePair == null) {
			return;
		}

		ItemStack craftResult = getResult(recipePair);
		IFabricatorRecipe recipe = recipePair.getRecipe();

		if (craftResult.isEmpty()
				|| !getItem(InventoryFabricator.SLOT_RESULT).isEmpty()) {
			return;
		}

		FluidStack liquid = recipe.getLiquid();

		NonNullList<ItemStack> crafting = CoreInventoryUtil.getStacks(
				craftingInventory,
				InventoryGhostCrafting.SLOT_CRAFTING_1,
				InventoryGhostCrafting.SLOT_CRAFTING_COUNT
		);

		if (!removeFromInventory(crafting, recipePair, false)) {
			return;
		}

		FluidStack drained = moltenTank.drain(
				liquid,
				IFluidHandler.FluidAction.SIMULATE
		);

		if (drained == null || !drained.isFluidStackIdentical(liquid)) {
			return;
		}

		if (!removeFromInventory(crafting, recipePair, true)) {
			return;
		}

		moltenTank.drain(
				liquid,
				IFluidHandler.FluidAction.EXECUTE
		);

		ItemStack plan = getItem(InventoryFabricator.SLOT_PLAN);

		if (!plan.isEmpty()) {
			Item planItem = plan.getItem();

			if (planItem instanceof ICraftingPlan craftingPlan) {
				ItemStack planUsed = craftingPlan.planUsed(
						plan,
						craftResult
				);

				setItem(InventoryFabricator.SLOT_PLAN, planUsed);
			}
		}

		setItem(InventoryFabricator.SLOT_RESULT, craftResult);
	}

	private boolean removeFromInventory(
			NonNullList<ItemStack> crafting,
			RecipePair<IFabricatorRecipe> recipePair,
			boolean doRemove
	) {
		net.minecraft.world.Container inventory = new InventoryMapper(
		        this,
		        InventoryFabricator.SLOT_INVENTORY_1,
		        InventoryFabricator.SLOT_INVENTORY_COUNT
		);

		return InventoryUtil.removeSets(
				inventory,
				1,
				crafting,
				null,
				true,
				true,
				false,
				doRemove
		);
	}

	@Override
	public boolean hasWork() {
		boolean hasRecipe = true;
		boolean hasLiquidResources = true;
		boolean hasResources = true;

		ItemStack plan = getItem(InventoryFabricator.SLOT_PLAN);

		RecipePair<IFabricatorRecipe> recipePair =
		        FabricatorRecipeManager.findMatchingRecipe(
		                plan,
		                createRecipeGrid()
		        );

		if (recipePair != null && !recipePair.isEmpty()) {
			IFabricatorRecipe recipe = recipePair.getRecipe();

			NonNullList<ItemStack> crafting = CoreInventoryUtil.getStacks(
					craftingInventory,
					InventoryGhostCrafting.SLOT_CRAFTING_1,
					InventoryGhostCrafting.SLOT_CRAFTING_COUNT
			);

			hasResources = removeFromInventory(crafting, recipePair, false);

			FluidStack toDrain = recipe.getLiquid();
			FluidStack drained = moltenTank.drain(
					toDrain,
					IFluidHandler.FluidAction.SIMULATE
			);

			hasLiquidResources =
					drained != null && drained.isFluidStackIdentical(toDrain);
		} else {
			hasRecipe = false;
		}

		IErrorLogic errorLogic = getErrorLogic();

		errorLogic.setCondition(!hasRecipe, EnumErrorCode.NO_RECIPE);
		errorLogic.setCondition(
				!hasLiquidResources,
				EnumErrorCode.NO_RESOURCE_LIQUID
		);
		errorLogic.setCondition(
				!hasResources,
				EnumErrorCode.NO_RESOURCE_INVENTORY
		);

		return hasRecipe;
	}

	/* DISPLAY */

	public int getHeatScaled(int scale) {
		return heat * scale / MAX_HEAT;
	}

	private int getMeltingPoint() {
		ItemStack metal = getItem(InventoryFabricator.SLOT_METAL);

		if (!metal.isEmpty()) {
			IFabricatorSmeltingRecipe smelt =
					FabricatorSmeltingRecipeManager.findMatchingSmelting(metal);

			if (smelt != null) {
				return smelt.getMeltingPoint();
			}
		} else if (moltenTank.getFluidAmount() > 0) {
			return meltingPoint;
		}

		return 0;
	}

	public int getMeltingPointScaled(int scale) {
		int meltingPoint = getMeltingPoint();

		if (meltingPoint <= 0) {
			return 0;
		}

		return meltingPoint * scale / MAX_HEAT;
	}

	public int getHeat() {
		return heat;
	}

	public void setHeat(int heat) {
		this.heat = heat;
	}

	public int getCurrentMeltingPoint() {
		return getMeltingPoint();
	}

	public void setCurrentMeltingPoint(int meltingPoint) {
		this.meltingPoint = meltingPoint;
	}

	/* INVENTORIES AND TANKS */

	public InventoryAdapter getCraftingInventory() {
		return craftingInventory;
	}

	@Override
	public TankManager getTankManager() {
		return tankManager;
	}

	@Override
	public <T> LazyOptional<T> getCapability(
			Capability<T> capability,
			@Nullable net.minecraft.core.Direction side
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

	/* GUI */

	@Override
	@Nullable
	public net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> getGui(
			Player player,
			int data
	) {
		return new GuiFabricator(
				data,
				player.getInventory(),
				this
		);
	}

	@Override
	@Nullable
	public AbstractContainerMenu getContainer(Player player, int data) {
		return new ContainerFabricator(
				data,
				player.getInventory(),
				this
		);
	}
	private InventoryCraftingForestry createRecipeGrid() {
	    InventoryCraftingForestry recipeGrid =
	            new InventoryCraftingForestry();

	    for (int slot = 0;
	            slot < InventoryGhostCrafting.SLOT_CRAFTING_COUNT;
	            slot++) {
	        recipeGrid.setItem(
	                slot,
	                craftingInventory.getItem(slot).copy()
	        );
	    }

	    return recipeGrid;
	}
}
