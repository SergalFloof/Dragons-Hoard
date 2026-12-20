
package dragonshoard.arboretum.apiculture.multiblock;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.climate.IClimateControlled;
import dragonshoard.arboretum.api.multiblock.IAlvearyComponent;
import dragonshoard.arboretum.api.multiblock.IMultiblockComponent;
import dragonshoard.arboretum.api.recipes.IHygroregulatorRecipe;
import dragonshoard.arboretum.apiculture.blocks.BlockAlvearyType;
import dragonshoard.arboretum.apiculture.inventory.InventoryHygroregulator;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.fluids.FilteredTank;
import dragonshoard.arboretum.core.fluids.FluidHelper;
import dragonshoard.arboretum.core.fluids.TankManager;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.arboretum.core.recipes.HygroregulatorManager;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraft.world.level.block.state.BlockState;

public class TileAlvearyHygroregulator extends TileAlveary
        implements ILiquidTankTile,
        IAlvearyComponent.Climatiser,
        IMultiblockComponent.HasInventory {

    private final TankManager tankManager;
    private final FilteredTank liquidTank;
    private final IInventoryAdapter inventory;

    private final LazyOptional<IFluidHandler> fluidCapability;

    @Nullable
    private IHygroregulatorRecipe currentRecipe;

    private int transferTime;

    public TileAlvearyHygroregulator(
            BlockEntityType<?> tileEntityType,
            BlockPos pos,
            BlockState state) {

        super(tileEntityType, pos, state, BlockAlvearyType.HYGRO);

        this.inventory = new InventoryHygroregulator(this);

        this.liquidTank = new FilteredTank(Constants.PROCESSOR_TANK_CAPACITY)
                .setFilters(HygroregulatorManager.getRecipeFluids());

        this.tankManager = new TankManager(this, liquidTank);

        this.fluidCapability = LazyOptional.of(() -> tankManager);
    }

    /* Inventory */

    @Override
    public IInventoryAdapter getInternalInventory() {
        return inventory;
    }

    @Override
    public boolean allowsAutomation() {
        return true;
    }

    /* Climate processing */

    @Override
    public void changeClimate(
            int tickCount,
            IClimateControlled climateControlled) {

        if (transferTime <= 0) {
            FluidStack fluid = liquidTank.getFluid();

            if (fluid != null && !fluid.isEmpty()) {
                currentRecipe = HygroregulatorManager.findMatchingRecipe(fluid);

                if (currentRecipe != null) {
                    liquidTank.drain(
                            currentRecipe.getResource().getAmount(),
                            IFluidHandler.FluidAction.EXECUTE
                    );

                    transferTime = currentRecipe.getTransferTime();
                }
            }
        }

        if (transferTime > 0) {
            transferTime--;

            if (currentRecipe != null) {
                climateControlled.addHumidityChange(
                        currentRecipe.getHumidChange(),
                        0.0F,
                        1.0F
                );

                climateControlled.addTemperatureChange(
                        currentRecipe.getTempChange(),
                        0.0F,
                        2.0F
                );
            } else {
                transferTime = 0;
            }
        }

        if (tickCount % 20 == 0) {
            // Check for suitable fluid containers in the input slot.
            FluidHelper.drainContainers(tankManager, this, 0);
        }
    }

    /* NBT loading and saving */

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        tankManager.readFromNBT(tag);

        transferTime = tag.getInt("TransferTime");

        currentRecipe = null;

        if (tag.contains("CurrentLiquid", CompoundTag.TAG_COMPOUND)) {
            FluidStack liquid = FluidStack.loadFluidStackFromNBT(
                    tag.getCompound("CurrentLiquid")
            );

            if (liquid != null && !liquid.isEmpty()) {
                currentRecipe = HygroregulatorManager.findMatchingRecipe(liquid);
            }
        }
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tankManager.writeToNBT(tag);

        tag.putInt("TransferTime", transferTime);

        if (currentRecipe != null) {
            CompoundTag liquidTag = new CompoundTag();

            currentRecipe.getResource().writeToNBT(liquidTag);

            tag.put("CurrentLiquid", liquidTag);
        }
    }

    /* Fluid handling */

    @Override
    public TankManager getTankManager() {
        return tankManager;
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction facing) {

        LazyOptional<T> inherited = super.getCapability(capability, facing);

        if (inherited.isPresent()) {
            return inherited;
        }

        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return fluidCapability.cast();
        }

        return LazyOptional.empty();
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidCapability.invalidate();
    }

    /* GUI */

    @Override
    @Nullable
    public AbstractContainerScreen<?> getGui(Player player, int data) {
        // TODO: Connect the migrated Hygroregulator screen.
        return null;
    }

    @Override
    @Nullable
    public AbstractContainerMenu getContainer(Player player, int data) {
        // TODO: Connect the registered Hygroregulator menu type.
        return null;
    }
}
