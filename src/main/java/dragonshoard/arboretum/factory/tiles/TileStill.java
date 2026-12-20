
package dragonshoard.arboretum.factory.tiles;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.recipes.IStillRecipe;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.fluids.FilteredTank;
import dragonshoard.arboretum.core.fluids.FluidHelper;
import dragonshoard.arboretum.core.fluids.TankManager;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.render.TankRenderInfo;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import dragonshoard.arboretum.core.tiles.TilePowered;
import dragonshoard.arboretum.factory.gui.ContainerStill;
import dragonshoard.arboretum.factory.gui.GuiStill;
import dragonshoard.arboretum.factory.inventory.InventoryStill;
import dragonshoard.arboretum.factory.recipes.StillRecipeManager;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class TileStill extends TilePowered implements ILiquidTankTile {

    private static final int ENERGY_PER_RECIPE_TIME = 200;

    private final FilteredTank resourceTank;
    private final FilteredTank productTank;
    private final TankManager tankManager;

    private final LazyOptional<IFluidHandler> fluidHandler;

    @Nullable
    private IStillRecipe currentRecipe;

    @Nullable
    private FluidStack bufferedLiquid;

    public TileStill(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(
                type,
                pos,
                state,
                1100,
                8000
        );

        setInternalInventory(new InventoryStill(this));

        resourceTank = new FilteredTank(
                Constants.PROCESSOR_TANK_CAPACITY,
                true,
                false
        );
        resourceTank.setFilters(StillRecipeManager.recipeFluidInputs);

        productTank = new FilteredTank(
                Constants.PROCESSOR_TANK_CAPACITY,
                false,
                true
        );
        productTank.setFilters(StillRecipeManager.recipeFluidOutputs);

        tankManager = new TankManager(
                this,
                resourceTank,
                productTank
        );

        fluidHandler = LazyOptional.of(() -> tankManager);
    }

    /* Loading and saving */

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tankManager.writeToNBT(tag);

        if (bufferedLiquid != null && !bufferedLiquid.isEmpty()) {
            CompoundTag buffer = new CompoundTag();
            bufferedLiquid.writeToNBT(buffer);
            tag.put("Buffer", buffer);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        tankManager.readFromNBT(tag);

        if (tag.contains("Buffer", CompoundTag.TAG_COMPOUND)) {
            bufferedLiquid = FluidStack.loadFluidStackFromNBT(
                    tag.getCompound("Buffer")
            );
        } else {
            bufferedLiquid = null;
        }
    }

    /* GUI synchronization */

    @Override
    public void writeGuiData(PacketBufferForestry data) {
        super.writeGuiData(data);
        tankManager.writeData(data);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void readGuiData(PacketBufferForestry data) {
        super.readGuiData(data);
        tankManager.readData(data);
    }

    /* Server updates */

    @Override
    protected void updateServerSide() {
        super.updateServerSide();

        if (updateOnInterval(20)) {
            FluidHelper.drainContainers(
                    tankManager,
                    this,
                    InventoryStill.SLOT_CAN
            );

            FluidStack fluidStack = productTank.getFluid();

            if (fluidStack != null && !fluidStack.isEmpty()) {
                FluidHelper.fillContainers(
                        tankManager,
                        this,
                        InventoryStill.SLOT_RESOURCE,
                        InventoryStill.SLOT_PRODUCT,
                        fluidStack.getFluid(),
                        true
                );
            }
        }
    }

    /* Processing */

    @Override
    protected boolean workCycle() {
        Preconditions.checkNotNull(currentRecipe);

        int cycles = currentRecipe.getCyclesPerUnit();

        FluidStack output = currentRecipe.getOutput();
        FluidStack product = output.copy();
        product.setAmount(output.getAmount() * cycles);

        productTank.fillInternal(
                product,
                IFluidHandler.FluidAction.EXECUTE
        );

        bufferedLiquid = null;

        return true;
    }

    private void checkRecipe() {
        FluidStack recipeLiquid = bufferedLiquid != null
                ? bufferedLiquid
                : resourceTank.getFluid();

        if (!StillRecipeManager.matches(currentRecipe, recipeLiquid)) {
            currentRecipe =
                    StillRecipeManager.findMatchingRecipe(recipeLiquid);

            int recipeTime = currentRecipe == null
                    ? 0
                    : currentRecipe.getCyclesPerUnit();

            setEnergyPerWorkCycle(
                    ENERGY_PER_RECIPE_TIME * recipeTime
            );

            setTicksPerWorkCycle(recipeTime);
        }
    }

    @Override
    public boolean hasWork() {
        checkRecipe();

        boolean hasRecipe = currentRecipe != null;
        boolean hasTankSpace = true;
        boolean hasLiquidResource = true;

        if (hasRecipe) {
            FluidStack output = currentRecipe.getOutput();

            hasTankSpace = productTank.fillInternal(
                    output,
                    IFluidHandler.FluidAction.SIMULATE
            ) == output.getAmount();

            if (bufferedLiquid == null) {
                int cycles = currentRecipe.getCyclesPerUnit();
                FluidStack input = currentRecipe.getInput();
                int drainAmount = cycles * input.getAmount();

                FluidStack drained = resourceTank.drain(
                        drainAmount,
                        IFluidHandler.FluidAction.SIMULATE
                );

                hasLiquidResource = drained != null
                        && !drained.isEmpty()
                        && drained.getAmount() == drainAmount;

                if (hasLiquidResource) {
                    bufferedLiquid = input.copy();
                    bufferedLiquid.setAmount(drainAmount);

                    resourceTank.drain(
                            drainAmount,
                            IFluidHandler.FluidAction.EXECUTE
                    );
                }
            }
        }

        IErrorLogic errorLogic = getErrorLogic();

        errorLogic.setCondition(
                !hasRecipe,
                EnumErrorCode.NO_RECIPE
        );

        errorLogic.setCondition(
                !hasTankSpace,
                EnumErrorCode.NO_SPACE_TANK
        );

        errorLogic.setCondition(
                !hasLiquidResource,
                EnumErrorCode.NO_RESOURCE_LIQUID
        );

        return hasRecipe && hasLiquidResource && hasTankSpace;
    }

    /* Tank information */

    @Override
    public TankRenderInfo getResourceTankInfo() {
        return new TankRenderInfo(resourceTank);
    }

    @Override
    public TankRenderInfo getProductTankInfo() {
        return new TankRenderInfo(productTank);
    }

    @Override
    public TankManager getTankManager() {
        return tankManager;
    }

    /* Fluid capability */

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction direction
    ) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return fluidHandler.cast();
        }

        return super.getCapability(capability, direction);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidHandler.invalidate();
    }

    /* GUI handlers */

    @Override
    @OnlyIn(Dist.CLIENT)
    public GuiStill getGui(Player player, int data) {
        return new GuiStill(
                data,
                player.getInventory(),
                this
        );
    }

    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return new ContainerStill(
                data,
                player.getInventory(),
                this
        );
    }
}
