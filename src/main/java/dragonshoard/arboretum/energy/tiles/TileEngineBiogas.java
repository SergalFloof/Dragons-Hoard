
package dragonshoard.arboretum.energy.tiles;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.fuels.EngineBronzeFuel;
import dragonshoard.arboretum.api.fuels.FuelManager;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.fluids.FilteredTank;
import dragonshoard.arboretum.core.fluids.FluidHelper;
import dragonshoard.arboretum.core.fluids.StandardTank;
import dragonshoard.arboretum.core.fluids.TankManager;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import dragonshoard.arboretum.core.tiles.TileEngine;
import dragonshoard.arboretum.energy.gui.ContainerEngineBiogas;
import dragonshoard.arboretum.energy.gui.GuiEngineBiogas;
import dragonshoard.arboretum.energy.inventory.InventoryEngineBiogas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class TileEngineBiogas extends TileEngine implements ILiquidTankTile {

    private final FilteredTank fuelTank;
    private final FilteredTank heatingTank;
    private final StandardTank burnTank;
    private final TankManager tankManager;

    private final LazyOptional<IFluidHandler> fluidHandler;

    private boolean shutdown;

    public TileEngineBiogas(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {

        super(
                type,
                pos,
                state,
                "engine.bronze",
                Constants.ENGINE_BRONZE_HEAT_MAX,
                300000
        );

        setInternalInventory(new InventoryEngineBiogas(this));

        fuelTank = new FilteredTank(Constants.ENGINE_TANK_CAPACITY)
                .setFilters(FuelManager.bronzeEngineFuel.keySet());

        heatingTank = new FilteredTank(
                Constants.ENGINE_TANK_CAPACITY,
                true,
                false
        ).setFilters(Fluids.LAVA);

        burnTank = new StandardTank(
                FluidType.BUCKET_VOLUME,
                false,
                false
        );

        tankManager = new TankManager(
                this,
                fuelTank,
                heatingTank,
                burnTank
        );

        fluidHandler = LazyOptional.of(() -> tankManager);
    }

    @Override
    public TankManager getTankManager() {
        return tankManager;
    }

    @Nullable
    public Fluid getBurnTankFluidType() {
        return burnTank.getFluidType();
    }

    @Override
    protected void updateServerSide() {
        super.updateServerSide();

        if (!updateOnInterval(20)) {
            return;
        }

        FluidHelper.drainContainers(
                tankManager,
                this,
                InventoryEngineBiogas.SLOT_CAN
        );

        IErrorLogic errorLogic = getErrorLogic();

        boolean hasHeat =
                getHeatLevel() > 0.2
                || heatingTank.getFluidAmount() > 0;

        errorLogic.setCondition(!hasHeat, EnumErrorCode.NO_HEAT);

        boolean hasFuel =
                burnTank.getFluidAmount() > 0
                || fuelTank.getFluidAmount() > 0;

        errorLogic.setCondition(!hasFuel, EnumErrorCode.NO_FUEL);
    }

    @Override
    protected void burn() {
        currentOutput = 0;

        if (!isRedstoneActivated()
                || (fuelTank.getFluidAmount() < FluidType.BUCKET_VOLUME
                && burnTank.getFluidAmount() <= 0)) {
            return;
        }

        double heatStage = getHeatLevel();

        if (heatStage > 0.25 && shutdown) {
            shutdown(false);
        } else if (shutdown
                && heatingTank.getFluidAmount() > 0
                && heatingTank.getFluidType() == Fluids.LAVA) {

            addHeat(Constants.ENGINE_HEAT_VALUE_LAVA);
            heatingTank.drain(1, IFluidHandler.FluidAction.EXECUTE);
        }

        if (heatStage > 0.2) {
            if (burnTank.getFluidAmount() > 0) {
                FluidStack drained = burnTank.drain(
                        1,
                        IFluidHandler.FluidAction.EXECUTE
                );

                currentOutput = determineFuelValue(drained);
                energyManager.generateEnergy(currentOutput);

                if (level != null) {
                    level.updateNeighbourForOutputSignal(
                            getBlockPos(),
                            getBlockState().getBlock()
                    );
                }
            } else {
                FluidStack fuel = fuelTank.drain(
                        FluidType.BUCKET_VOLUME,
                        IFluidHandler.FluidAction.EXECUTE
                );

                int burnTime = determineBurnTime(fuel);

                if (!fuel.isEmpty()) {
                    fuel.setAmount(burnTime);
                }

                burnTank.setCapacity(burnTime);
                burnTank.setFluid(fuel);
            }
        } else {
            shutdown(true);
        }
    }

    private void shutdown(boolean value) {
        shutdown = value;
    }

    @Override
    protected int dissipateHeat() {
        if (heat <= 0) {
            return 0;
        }

        int loss = 1;

        if (!isBurning()) {
            loss++;
        }

        if (getHeatLevel() > 0.55) {
            loss++;
        }

        if (fuelTank.getFluidAmount() > 0) {
            FluidStack fuelFluidStack = fuelTank.getFluid();

            if (fuelFluidStack != null && !fuelFluidStack.isEmpty()) {
                EngineBronzeFuel fuel =
                        FuelManager.bronzeEngineFuel.get(
                                fuelFluidStack.getFluid()
                        );

                if (fuel != null) {
                    loss *= fuel.getDissipationMultiplier();
                }
            }
        }

        heat -= loss;
        return loss;
    }

    @Override
    protected int generateHeat() {
        int generate = 0;

        if (isRedstoneActivated() && burnTank.getFluidAmount() > 0) {
            double heatStage = getHeatLevel();

            if (heatStage >= 0.75) {
                generate += Constants.ENGINE_BRONZE_HEAT_GENERATION_ENERGY * 3;
            } else if (heatStage > 0.24) {
                generate += Constants.ENGINE_BRONZE_HEAT_GENERATION_ENERGY * 2;
            } else if (heatStage > 0.2) {
                generate += Constants.ENGINE_BRONZE_HEAT_GENERATION_ENERGY;
            }
        }

        heat += generate;
        return generate;
    }

    private static int determineFuelValue(@Nullable FluidStack fluidStack) {
        if (fluidStack == null || fluidStack.isEmpty()) {
            return 0;
        }

        EngineBronzeFuel fuel =
                FuelManager.bronzeEngineFuel.get(fluidStack.getFluid());

        return fuel == null ? 0 : fuel.getPowerPerCycle();
    }

    private static int determineBurnTime(@Nullable FluidStack fluidStack) {
        if (fluidStack == null || fluidStack.isEmpty()) {
            return 0;
        }

        EngineBronzeFuel fuel =
                FuelManager.bronzeEngineFuel.get(fluidStack.getFluid());

        return fuel == null ? 0 : fuel.getBurnDuration();
    }

    @Override
    protected boolean isBurning() {
        return mayBurn() && burnTank.getFluidAmount() > 0;
    }

    @Override
    public int getBurnTimeRemainingScaled(int scale) {
        if (burnTank.getCapacity() == 0) {
            return 0;
        }

        return burnTank.getFluidAmount() * scale / burnTank.getCapacity();
    }

    public int getOperatingTemperatureScaled(int scale) {
        return (int) Math.round(
                heat * scale / (maxHeat * 0.2)
        );
    }

    // Saving and loading

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putBoolean("shutdown", shutdown);
        tankManager.writeToNBT(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        shutdown = tag.getBoolean("shutdown");
        tankManager.readFromNBT(tag);
    }

    // Network synchronization

    @Override
    public void writeData(PacketBufferForestry data) {
        super.writeData(data);

        data.writeBoolean(shutdown);
        tankManager.writeData(data);
    }

    @Override
    public void readData(PacketBufferForestry data) {
        super.readData(data);

        shutdown = data.readBoolean();
        tankManager.readData(data);
    }

    // Fluid capability

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction side) {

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

    // GUI

    @Nullable
    @Override
    public GuiEngineBiogas getGui(Player player, int data) {
        return new GuiEngineBiogas(
                data,
                player.getInventory(),
                this
        );
    }

    @Nullable
    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return new ContainerEngineBiogas(
                0,
                player.getInventory(),
                this
        );
    }

    @Nullable
    @Override
    public AbstractContainerMenu getContainer(
            Player player,
            int containerId,
            int data
    ) {
        return new ContainerEngineBiogas(
                containerId,
                player.getInventory(),
                this
        );
    }
}
