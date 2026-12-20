package dragonshoard.arboretum.climatology.tiles;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.climate.ClimateCapabilities;
import dragonshoard.arboretum.api.climate.ClimateType;
import dragonshoard.arboretum.api.climate.IClimateHousing;
import dragonshoard.arboretum.api.climate.IClimateManipulator;
import dragonshoard.arboretum.api.climate.IClimateState;
import dragonshoard.arboretum.api.climate.IClimateTransformer;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.recipes.IHygroregulatorRecipe;
import dragonshoard.arboretum.climatology.gui.ContainerHabitatFormer;
import dragonshoard.arboretum.climatology.gui.GuiHabitatFormer;
import dragonshoard.arboretum.climatology.inventory.InventoryHabitatFormer;
import dragonshoard.arboretum.core.climate.ClimateTransformer;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.fluids.FilteredTank;
import dragonshoard.arboretum.core.fluids.FluidHelper;
import dragonshoard.arboretum.core.fluids.ITankManager;
import dragonshoard.arboretum.core.fluids.TankManager;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.recipes.HygroregulatorManager;
import dragonshoard.arboretum.core.tiles.IClimatised;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import dragonshoard.arboretum.core.tiles.TilePowered;
import dragonshoard.arboretum.energy.EnergyManager;

import java.io.IOException;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class TileHabitatFormer extends TilePowered
        implements IClimateHousing, IClimatised, ILiquidTankTile {

    private static final String TRANSFORMER_KEY = "Transformer";

    private final ClimateTransformer transformer;
    private final FilteredTank resourceTank;
    private final TankManager tankManager;

    @Nullable
    private FluidStack cachedStack;

    public TileHabitatFormer(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state, 1200, 10000);

        transformer = new ClimateTransformer(this);

        setInternalInventory(new InventoryHabitatFormer(this));

        resourceTank = new FilteredTank(Constants.PROCESSOR_TANK_CAPACITY)
                .setFilters(HygroregulatorManager.getRecipeFluids());

        tankManager = new TankManager(this, resourceTank);

        setTicksPerWorkCycle(10);
        setEnergyPerWorkCycle(0);
    }

    @Override
    public ITankManager getTankManager() {
        return tankManager;
    }

    @Override
    public void onRemoval() {
        transformer.removeTransformer();
    }

    @Override
    protected void updateServerSide() {
        super.updateServerSide();

        transformer.update();

        if (updateOnInterval(20)) {
            FluidHelper.drainContainers(tankManager, this, 0);
        }
    }

    @Override
    public boolean hasWork() {
        return true;
    }

    @Override
    protected boolean workCycle() {
        IErrorLogic errorLogic = getErrorLogic();
        IClimateState currentState = transformer.getCurrent();
        IClimateState changedState = transformer.getTarget().subtract(currentState);
        IClimateState difference = getClimateDifference();

        cachedStack = null;

        if (difference.getHumidity() != 0.0F) {
            updateHumidity(errorLogic, changedState);
        }

        if (difference.getTemperature() != 0.0F) {
            updateTemperature(errorLogic, changedState);
        }

        return true;
    }

    private void updateHumidity(
            IErrorLogic errorLogic,
            IClimateState changedState
    ) {
        IClimateManipulator manipulator =
                transformer.createManipulator(ClimateType.HUMIDITY).build();

        if (manipulator.canAdd()) {
            errorLogic.setCondition(false, EnumErrorCode.WRONG_RESOURCE);

            int currentCost = getFluidCost(changedState);

            if (resourceTank.drain(currentCost, IFluidHandler.FluidAction.SIMULATE) != null) {
                IClimateState simulatedState = changedState.toImmutable()
                        .add(manipulator.addChange(true));

                int fluidCost = getFluidCost(simulatedState);

                if (resourceTank.drain(fluidCost, IFluidHandler.FluidAction.SIMULATE) != null) {
                    cachedStack = resourceTank.drain(fluidCost, IFluidHandler.FluidAction.EXECUTE);
                    manipulator.addChange(false);
                } else {
                    cachedStack = resourceTank.drain(currentCost, IFluidHandler.FluidAction.EXECUTE);
                }

                errorLogic.setCondition(false, EnumErrorCode.NO_RESOURCE_LIQUID);
            } else {
                manipulator.removeChange(false);
                errorLogic.setCondition(true, EnumErrorCode.NO_RESOURCE_LIQUID);
            }
        } else {
            if (resourceTank.isEmpty()) {
                errorLogic.setCondition(true, EnumErrorCode.NO_RESOURCE_LIQUID);
            } else {
                errorLogic.setCondition(true, EnumErrorCode.WRONG_RESOURCE);
                errorLogic.setCondition(false, EnumErrorCode.NO_RESOURCE_LIQUID);
            }
        }

        manipulator.finish();
    }

    private void updateTemperature(
            IErrorLogic errorLogic,
            IClimateState changedState
    ) {
        IClimateManipulator manipulator =
                transformer.createManipulator(ClimateType.TEMPERATURE)
                        .setAllowBackwards()
                        .build();

        EnergyManager energyManager = getEnergyManager();
        int currentCost = getEnergyCost(changedState);

        if (energyManager.extractEnergy(currentCost, true) > 0) {
            IClimateState simulatedState = manipulator.addChange(true);
            int energyCost = getEnergyCost(simulatedState);

            if (energyManager.extractEnergy(energyCost, true) > 0) {
                energyManager.extractEnergy(energyCost, false);
                manipulator.addChange(false);
            } else {
                energyManager.extractEnergy(currentCost, false);
            }

            errorLogic.setCondition(false, EnumErrorCode.NO_POWER);
        } else {
            manipulator.removeChange(false);
            errorLogic.setCondition(true, EnumErrorCode.NO_POWER);
        }

        manipulator.finish();
    }

    private int getFluidCost(IClimateState state) {
        FluidStack fluid = resourceTank.getFluid();

        if (fluid == null) {
            return 0;
        }

        IHygroregulatorRecipe recipe =
                HygroregulatorManager.findMatchingRecipe(fluid);

        if (recipe == null) {
            return 0;
        }

        return Math.round(
                (1.0F + Math.abs(state.getHumidity()))
                        * transformer.getCostModifier()
                        * recipe.getResource().getAmount()
        );
    }

    private int getEnergyCost(IClimateState state) {
        return Math.round(
                (1.0F + Math.abs(state.getTemperature()))
                        * transformer.getCostModifier()
        );
    }

    @Override
    public float getChangeForState(
            ClimateType type,
            IClimateManipulator manipulator
    ) {
        if (type == ClimateType.HUMIDITY) {
            FluidStack fluid = resourceTank.getFluid();

            if (fluid != null) {
                IHygroregulatorRecipe recipe =
                        HygroregulatorManager.findMatchingRecipe(fluid);

                if (recipe != null) {
                    return recipe.getHumidChange()
                            / transformer.getSpeedModifier();
                }
            }
        }

        float fluidChange = 0.0F;

        if (cachedStack != null) {
            IHygroregulatorRecipe recipe =
                    HygroregulatorManager.findMatchingRecipe(cachedStack);

            if (recipe != null) {
                fluidChange = Math.abs(recipe.getTempChange());
            }
        }

        return (0.05F + fluidChange) * 0.5F
                / transformer.getSpeedModifier();
    }

    private IClimateState getClimateDifference() {
        IClimateState defaultState = transformer.getDefault();
        IClimateState targetedState = transformer.getTarget();

        return targetedState.subtract(defaultState);
    }

    @Override
    public void markNetworkUpdate() {
        setNeedsNetworkUpdate();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public AbstractContainerScreen<?> getGui(Player player, int data) {
        return new GuiHabitatFormer(player, this);
    }

    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return new ContainerHabitatFormer(0, player, this);
    }

    @Override
    public EnumTemperature getTemperature() {
        return EnumTemperature.getFromValue(getExactTemperature());
    }

    @Override
    public EnumHumidity getHumidity() {
        return EnumHumidity.getFromValue(getExactHumidity());
    }

    @Override
    public Biome getBiome() {
        return getLevel().getBiome(getBlockPos()).value();
    }

    @Override
    public float getExactTemperature() {
        return transformer.getCurrent().getTemperature();
    }

    @Override
    public float getExactHumidity() {
        return transformer.getCurrent().getHumidity();
    }

    @Override
    public IClimateTransformer getTransformer() {
        return transformer;
    }

    @Override
    public void writeGuiData(PacketBufferForestry data) {
        super.writeGuiData(data);
        transformer.writeData(data);
    }

    @Override
    public void readGuiData(PacketBufferForestry data) {
        super.readGuiData(data);
        readTransformerData(data);
    }

    @Override
    protected void saveAdditional(CompoundTag data) {
        super.saveAdditional(data);

        tankManager.writeToNBT(data);

        data.put(
                TRANSFORMER_KEY,
                transformer.writeToNBT(new CompoundTag())
        );
    }

    @Override
    public void load(CompoundTag data) {
        super.load(data);

        tankManager.readFromNBT(data);

        if (data.contains(TRANSFORMER_KEY)) {
            transformer.readFromNBT(data.getCompound(TRANSFORMER_KEY));
        }
    }

    @Override
    public void writeData(PacketBufferForestry data) {
        super.writeData(data);
        tankManager.writeData(data);
        transformer.writeData(data);
    }

    @Override
    public void readData(PacketBufferForestry data) {
        super.readData(data);
        tankManager.readData(data);
        readTransformerData(data);
    }

    private void readTransformerData(PacketBufferForestry data) {
        try {
            transformer.readData(data);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Failed to read Habitat Former climate data",
                    exception
            );
        }
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction direction
    ) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return LazyOptional.of(() -> tankManager).cast();
        }

        if (capability == ClimateCapabilities.CLIMATE_TRANSFORMER) {
            return LazyOptional.of(() -> transformer).cast();
        }

        return super.getCapability(capability, direction);
    }
}