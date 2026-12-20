
package dragonshoard.arboretum.factory.tiles;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.fuels.FermenterFuel;
import dragonshoard.arboretum.api.fuels.FuelManager;
import dragonshoard.arboretum.api.recipes.IFermenterRecipe;
import dragonshoard.arboretum.api.recipes.IVariableFermentable;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.fluids.FilteredTank;
import dragonshoard.arboretum.core.fluids.FluidHelper;
import dragonshoard.arboretum.core.fluids.TankManager;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.render.TankRenderInfo;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import dragonshoard.arboretum.core.tiles.TilePowered;
import dragonshoard.arboretum.factory.gui.ContainerFermenter;
import dragonshoard.arboretum.factory.gui.GuiFermenter;
import dragonshoard.arboretum.factory.inventory.InventoryFermenter;
import dragonshoard.arboretum.factory.recipes.FermenterRecipeManager;
import dragonshoard.arboretum.factory.triggers.FactoryTriggers;

import java.util.Collection;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;



public class TileFermenter extends TilePowered implements ILiquidTankTile {

    private final FilteredTank resourceTank;
    private final FilteredTank productTank;
    private final TankManager tankManager;

    private final LazyOptional<IFluidHandler> fluidHandler;

    @Nullable
    private IFermenterRecipe currentRecipe;

    private float currentResourceModifier = 1.0F;

    // These are shared directly with ContainerFermenter.
    public final DataSlot fuelBurnTimeData = DataSlot.standalone();
    public final DataSlot fuelTotalTimeData = DataSlot.standalone();
    public final DataSlot fermentationTimeData = DataSlot.standalone();
    public final DataSlot fermentationTotalTimeData = DataSlot.standalone();

    private int fuelCurrentFerment;

    public TileFermenter(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state, 2000, 8000);

        setEnergyPerWorkCycle(4200);
        setInternalInventory(new InventoryFermenter(this));

        resourceTank = new FilteredTank(
                Constants.PROCESSOR_TANK_CAPACITY,
                true,
                false
        );
        resourceTank.setFilters(FermenterRecipeManager.recipeFluidInputs);

        productTank = new FilteredTank(
                Constants.PROCESSOR_TANK_CAPACITY,
                false,
                true
        );
        productTank.setFilters(FermenterRecipeManager.recipeFluidOutputs);

        tankManager = new TankManager(this, resourceTank, productTank);
        fluidHandler = LazyOptional.of(() -> tankManager);
    }

    // Saving and loading

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putInt("FermentationTime", fermentationTimeData.get());
        tag.putInt("FermentationTotalTime", fermentationTotalTimeData.get());
        tag.putInt("FuelBurnTime", fuelBurnTimeData.get());
        tag.putInt("FuelTotalTime", fuelTotalTimeData.get());
        tag.putInt("FuelCurrentFerment", fuelCurrentFerment);

        tankManager.writeToNBT(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        fermentationTimeData.set(tag.getInt("FermentationTime"));
        fermentationTotalTimeData.set(tag.getInt("FermentationTotalTime"));
        fuelBurnTimeData.set(tag.getInt("FuelBurnTime"));
        fuelTotalTimeData.set(tag.getInt("FuelTotalTime"));
        fuelCurrentFerment = tag.getInt("FuelCurrentFerment");

        tankManager.readFromNBT(tag);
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

    // Updating

    @Override
    protected void updateServerSide() {
        super.updateServerSide();

        if (updateOnInterval(20)) {
            FluidHelper.drainContainers(
                    tankManager,
                    this,
                    InventoryFermenter.SLOT_INPUT
            );

            FluidStack fluidStack = productTank.getFluid();

            if (fluidStack != null && !fluidStack.isEmpty()) {
                FluidHelper.fillContainers(
                        tankManager,
                        this,
                        InventoryFermenter.SLOT_CAN_INPUT,
                        InventoryFermenter.SLOT_CAN_OUTPUT,
                        fluidStack.getFluid(),
                        true
                );
            }
        }
    }

    // Processing

    @Override
    protected boolean workCycle() {
        if (currentRecipe == null) {
            return false;
        }

        int fermented = Math.min(
                fermentationTimeData.get(),
                fuelCurrentFerment
        );

        int productAmount = Math.round(
                fermented
                        * currentRecipe.getModifier()
                        * currentResourceModifier
        );

        productTank.fillInternal(
                new FluidStack(currentRecipe.getOutput(), productAmount),
                IFluidHandler.FluidAction.EXECUTE
        );

        fuelBurnTimeData.set(fuelBurnTimeData.get() - 1);

        resourceTank.drain(
                fermented,
                IFluidHandler.FluidAction.EXECUTE
        );

        fermentationTimeData.set(
                fermentationTimeData.get() - fermented
        );

        if (fermentationTimeData.get() > 0) {
            return false;
        }

        currentRecipe = null;
        return true;
    }

    private void checkRecipe() {
        if (currentRecipe != null) {
            return;
        }

        var resource = getItem(InventoryFermenter.SLOT_RESOURCE);
        FluidStack fluid = resourceTank.getFluid();

        if (fluid != null && !fluid.isEmpty()) {
            currentRecipe = FermenterRecipeManager.findMatchingRecipe(
                    resource,
                    fluid
            );
        }

        int fermentationValue = currentRecipe == null
                ? 0
                : currentRecipe.getFermentationValue();

        fermentationTotalTimeData.set(fermentationValue);
        fermentationTimeData.set(fermentationValue);

        if (currentRecipe != null) {
            currentResourceModifier = determineResourceMod(resource);
            removeItem(InventoryFermenter.SLOT_RESOURCE, 1);
        }
    }

    private void checkFuel() {
        if (fuelBurnTimeData.get() <= 0) {
            var fuel = getItem(InventoryFermenter.SLOT_FUEL);

            if (!fuel.isEmpty()) {
                FermenterFuel fermenterFuel =
                        FuelManager.fermenterFuel.get(fuel);

                if (fermenterFuel != null) {
                    fuelBurnTimeData.set(fermenterFuel.getBurnDuration());
                    fuelTotalTimeData.set(fermenterFuel.getBurnDuration());
                    fuelCurrentFerment = fermenterFuel.getFermentPerCycle();

                    removeItem(InventoryFermenter.SLOT_FUEL, 1);
                }
            }
        }
    }

    private static float determineResourceMod(
            net.minecraft.world.item.ItemStack itemStack
    ) {
        if (!(itemStack.getItem() instanceof IVariableFermentable fermentable)) {
            return 1.0F;
        }

        return fermentable.getFermentationModifier(itemStack);
    }

    // Resource and fuel checks

    @Override
    public boolean hasResourcesMin(float percentage) {
        var stack = getItem(InventoryFermenter.SLOT_RESOURCE);

        if (stack.isEmpty()) {
            return false;
        }

        return (float) stack.getCount() / stack.getMaxStackSize() > percentage;
    }

    @Override
    public boolean hasFuelMin(float percentage) {
        var stack = getItem(InventoryFermenter.SLOT_FUEL);

        if (stack.isEmpty()) {
            return false;
        }

        return (float) stack.getCount() / stack.getMaxStackSize() > percentage;
    }

    @Override
    public boolean hasWork() {
        checkRecipe();
        checkFuel();

        int fermented = Math.min(
                fermentationTimeData.get(),
                fuelCurrentFerment
        );

        boolean hasRecipe = currentRecipe != null;
        boolean hasFuel = fuelBurnTimeData.get() > 0;

        boolean hasResource = fermentationTimeData.get() > 0
                || !getItem(InventoryFermenter.SLOT_RESOURCE).isEmpty();

        FluidStack drained = resourceTank.drain(
                fermented,
                IFluidHandler.FluidAction.SIMULATE
        );

        boolean hasFluidResource = drained != null
                && drained.getAmount() == fermented;

        boolean hasFluidSpace = true;

        if (hasRecipe) {
            int productAmount = Math.round(
                    fermented
                            * currentRecipe.getModifier()
                            * currentResourceModifier
            );

            Fluid output = currentRecipe.getOutput();

            FluidStack fluidStack = new FluidStack(output, productAmount);

            hasFluidSpace = productTank.fillInternal(
                    fluidStack,
                    IFluidHandler.FluidAction.SIMULATE
            ) == fluidStack.getAmount();
        }

        IErrorLogic errorLogic = getErrorLogic();

        errorLogic.setCondition(!hasRecipe, EnumErrorCode.NO_RECIPE);
        errorLogic.setCondition(!hasFuel, EnumErrorCode.NO_FUEL);
        errorLogic.setCondition(!hasResource, EnumErrorCode.NO_RESOURCE);
        errorLogic.setCondition(
                !hasFluidResource,
                EnumErrorCode.NO_RESOURCE_LIQUID
        );
        errorLogic.setCondition(
                !hasFluidSpace,
                EnumErrorCode.NO_SPACE_TANK
        );

        return hasRecipe
                && hasFuel
                && hasResource
                && hasFluidResource
                && hasFluidSpace;
    }

    // Progress information

    public int getBurnTimeRemainingScaled(int scale) {
        int totalTime = fuelTotalTimeData.get();

        if (totalTime == 0) {
            return 0;
        }

        return fuelBurnTimeData.get() * scale / totalTime;
    }

    public int getFermentationProgressScaled(int scale) {
        int totalTime = fermentationTotalTimeData.get();

        if (totalTime == 0) {
            return 0;
        }

        return fermentationTimeData.get() * scale / totalTime;
    }

    // Tank information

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


    // Fluid capability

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

    // GUI handlers

    @Override
    @OnlyIn(Dist.CLIENT)
    public GuiFermenter getGui(Player player, int data) {
        return new GuiFermenter(
                data,
                player.getInventory(),
                this
        );
    }

    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return new ContainerFermenter(
                data,
                player.getInventory(),
                this
        );
    }
}
