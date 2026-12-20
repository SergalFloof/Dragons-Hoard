package dragonshoard.arboretum.factory.tiles;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.ContainerHelper;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.recipes.ICarpenterRecipe;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.fluids.FilteredTank;
import dragonshoard.arboretum.core.fluids.FluidHelper;
import dragonshoard.arboretum.core.fluids.TankManager;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.recipes.RecipePair;
import dragonshoard.arboretum.core.render.TankRenderInfo;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import dragonshoard.arboretum.core.tiles.TilePowered;
import dragonshoard.arboretum.core.utils.InventoryUtil;
import dragonshoard.arboretum.factory.gui.ContainerCarpenter;
import dragonshoard.arboretum.factory.gui.GuiCarpenter;
import dragonshoard.arboretum.factory.inventory.InventoryCarpenter;
import dragonshoard.arboretum.factory.recipes.CarpenterRecipeManager;
import dragonshoard.arboretum.worktable.inventory.InventoryCraftingForestry;
import dragonshoard.core.util.CoreInventoryUtil;
import dragonshoard.core.world.IItemStackDisplay;

public class TileCarpenter extends TilePowered
        implements ILiquidTankTile, IItemStackDisplay {

    private static final int TICKS_PER_RECIPE_TIME = 1;
    private static final int ENERGY_PER_WORK_CYCLE = 2040;
    private static final int ENERGY_PER_RECIPE_TIME =
            ENERGY_PER_WORK_CYCLE / 10;

    private final FilteredTank resourceTank;
    private final TankManager tankManager;
    private final InventoryCraftingForestry craftingInventory;
    private final SimpleContainer craftPreviewInventory;

    @Nullable
    private ICarpenterRecipe currentRecipe;

    public TileCarpenter(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state, 1100, 4000);

        setEnergyPerWorkCycle(ENERGY_PER_WORK_CYCLE);

        resourceTank = new FilteredTank(
                Constants.PROCESSOR_TANK_CAPACITY
        ).setFilters(CarpenterRecipeManager.getRecipeFluids());

        craftingInventory = new InventoryCraftingForestry();
        craftPreviewInventory = new SimpleContainer(1);

        setInternalInventory(new InventoryCarpenter(this));

        tankManager = new TankManager(this, resourceTank);
    }

    private ItemStack getBoxStack() {
        return getItem(InventoryCarpenter.SLOT_BOX);
    }

    /* Saving and loading */

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tankManager.writeToNBT(tag);

        NonNullList<ItemStack> craftingItems =
                NonNullList.withSize(
                        craftingInventory.getContainerSize(),
                        ItemStack.EMPTY
                );

        for (int i = 0; i < craftingInventory.getContainerSize(); i++) {
            craftingItems.set(i, craftingInventory.getItem(i));
        }

        CompoundTag craftingTag = new CompoundTag();
        ContainerHelper.saveAllItems(craftingTag, craftingItems);
        tag.put("CraftingInventory", craftingTag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        tankManager.readFromNBT(tag);

        NonNullList<ItemStack> craftingItems =
                NonNullList.withSize(
                        craftingInventory.getContainerSize(),
                        ItemStack.EMPTY
                );

        CompoundTag craftingTag = tag.getCompound("CraftingInventory");
        ContainerHelper.loadAllItems(craftingTag, craftingItems);

        for (int i = 0; i < craftingInventory.getContainerSize(); i++) {
            craftingInventory.setItem(i, craftingItems.get(i));
        }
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

    /* Recipe handling */

    public void checkRecipe() {
        if (level == null || level.isClientSide) {
            return;
        }

        if (CarpenterRecipeManager.matches(
                currentRecipe,
                resourceTank.getFluid(),
                getBoxStack(),
                craftingInventory
        ) == null) {

            RecipePair<ICarpenterRecipe> recipePair =
                    CarpenterRecipeManager.findMatchingRecipe(
                            resourceTank.getFluid(),
                            getBoxStack(),
                            craftingInventory
                    );

            currentRecipe = recipePair == null
                    ? null
                    : recipePair.getRecipe();

            if (currentRecipe != null) {
                int recipeTime = currentRecipe.getPackagingTime();

                setTicksPerWorkCycle(
                        recipeTime * TICKS_PER_RECIPE_TIME
                );

                setEnergyPerWorkCycle(
                        recipeTime * ENERGY_PER_RECIPE_TIME
                );

                craftPreviewInventory.setItem(
                        0,
                        currentRecipe.getCraftingGridRecipe()
                                .getOutput().copy()
                );
            } else {
                craftPreviewInventory.setItem(0, ItemStack.EMPTY);
            }
        }
    }

    @Override
    protected void updateServerSide() {
        super.updateServerSide();

        if (updateOnInterval(20)) {
            FluidHelper.drainContainers(
                    tankManager,
                    this,
                    InventoryCarpenter.SLOT_CAN_INPUT
            );
        }
    }

    /* Processing */

    @Override
    protected boolean workCycle() {
        if (!removeLiquidResources(true)) {
            return false;
        }

        if (!removeItemResources(true)) {
            return false;
        }

        if (currentRecipe != null) {
            ItemStack pendingProduct =
                    currentRecipe.getCraftingGridRecipe().getOutput();

            CoreInventoryUtil.tryAddStack(
                    this,
                    pendingProduct,
                    InventoryCarpenter.SLOT_PRODUCT,
                    InventoryCarpenter.SLOT_PRODUCT_COUNT,
                    true
            );
        }

        return true;
    }

    private boolean removeLiquidResources(boolean doRemove) {
        if (currentRecipe == null) {
            return true;
        }

        FluidStack requiredFluid = currentRecipe.getFluidResource();

        if (requiredFluid == null || requiredFluid.isEmpty()) {
            return true;
        }

        FluidStack drained = resourceTank.drain(
                requiredFluid,
                doRemove
                        ? IFluidHandler.FluidAction.EXECUTE
                        : IFluidHandler.FluidAction.SIMULATE
        );

        return !drained.isEmpty()
                && drained.isFluidEqual(requiredFluid)
                && drained.getAmount() == requiredFluid.getAmount();
    }

    private boolean removeItemResources(boolean doRemove) {
        if (currentRecipe == null) {
            return true;
        }

        if (!currentRecipe.getBox().isEmpty()) {
            ItemStack box = getItem(InventoryCarpenter.SLOT_BOX);

            if (box.isEmpty()) {
                return false;
            }

            if (doRemove) {
                removeItem(InventoryCarpenter.SLOT_BOX, 1);
            }
        }

        NonNullList<ItemStack> craftingSets = CoreInventoryUtil.getStacks(
                craftingInventory,
                0,
                craftingInventory.getContainerSize()
        );

        net.minecraft.world.Container inventory =
                new dragonshoard.core.inventory.wrappers.InventoryMapper(
                        this,
                        InventoryCarpenter.SLOT_INVENTORY_1,
                        InventoryCarpenter.SLOT_INVENTORY_COUNT
                );

        return InventoryUtil.removeSets(
                inventory,
                1,
                craftingSets,
                null,
                true,
                true,
                false,
                doRemove
        );
    }

    /* State information */

    @Override
    public boolean hasWork() {
        if (updateOnInterval(20)) {
            checkRecipe();
        }

        boolean hasRecipe = currentRecipe != null;
        boolean hasLiquidResources = true;
        boolean hasItemResources = true;
        boolean canAdd = true;

        if (hasRecipe) {
            hasLiquidResources = removeLiquidResources(false);
            hasItemResources = removeItemResources(false);

            ItemStack pendingProduct =
                    currentRecipe.getCraftingGridRecipe().getOutput();

            canAdd = CoreInventoryUtil.tryAddStack(
                    this,
                    pendingProduct,
                    InventoryCarpenter.SLOT_PRODUCT,
                    InventoryCarpenter.SLOT_PRODUCT_COUNT,
                    true,
                    false
            );
        }

        IErrorLogic errorLogic = getErrorLogic();

        errorLogic.setCondition(
                !hasRecipe,
                EnumErrorCode.NO_RECIPE
        );

        errorLogic.setCondition(
                !hasLiquidResources,
                EnumErrorCode.NO_RESOURCE_LIQUID
        );

        errorLogic.setCondition(
                !hasItemResources,
                EnumErrorCode.NO_RESOURCE_INVENTORY
        );

        errorLogic.setCondition(
                !canAdd,
                EnumErrorCode.NO_SPACE_INVENTORY
        );

        return hasRecipe
                && hasItemResources
                && hasLiquidResources
                && canAdd;
    }

    /* Tank and inventory access */

    @Override
    public TankRenderInfo getResourceTankInfo() {
        return new TankRenderInfo(resourceTank);
    }

    public CraftingContainer getCraftingInventory() {
        return craftingInventory;
    }

    public SimpleContainer getCraftPreviewInventory() {
        return craftPreviewInventory;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void handleItemStackForDisplay(ItemStack itemStack) {
        craftPreviewInventory.setItem(0, itemStack.copy());
    }

    @Override
    public TankManager getTankManager() {
        return tankManager;
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction direction
    ) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return LazyOptional.of(() -> tankManager).cast();
        }

        return super.getCapability(capability, direction);
    }

    /* Container */

    @Override
    public ContainerCarpenter getContainer(Player player, int data) {
        return new ContainerCarpenter(
                data,
                player.getInventory(),
                this
        );
    }
    
    @Override
    @OnlyIn(Dist.CLIENT)
    public GuiCarpenter getGui(Player player, int data) {
    	return new GuiCarpenter(data, player.getInventory(), this);
    }
}