
package dragonshoard.arboretum.core.climate;

import java.io.IOException;

import dragonshoard.arboretum.api.climate.ClimateManager;
import dragonshoard.arboretum.api.climate.ClimateType;
import dragonshoard.arboretum.api.climate.IClimateHousing;
import dragonshoard.arboretum.api.climate.IClimateManipulatorBuilder;
import dragonshoard.arboretum.api.climate.IClimateState;
import dragonshoard.arboretum.api.climate.IClimateTransformer;
import dragonshoard.arboretum.api.climate.IWorldClimateHolder;
import dragonshoard.arboretum.api.core.INbtReadable;
import dragonshoard.arboretum.api.core.INbtWritable;
import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.network.IStreamable;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class ClimateTransformer implements IClimateTransformer, IStreamable, INbtReadable, INbtWritable {

    private static final String CURRENT_STATE_KEY = "Current";
    private static final String TARGETED_STATE_KEY = "Target";
    private static final String CIRCULAR_KEY = "Circular";
    private static final String RANGE_KEY = "Range";

    // The tile entity that provides this logic.
    protected final IClimateHousing housing;

    // The state that this logic targets to reach.
    private IClimateState targetedState;

    // The current climate state of this logic.
    private IClimateState currentState;

    // The climate state of the biome at the position of this tile.
    private IClimateState defaultState;

    // The range of the habitat former in blocks in one direction.
    private int range;

    // The area of the former in blocks.
    private int area;

    // True if update() was called at least once.
    private boolean addedToWorld;

    // True if the area of the former is circular.
    private boolean circular;

    public ClimateTransformer(IClimateHousing housing) {
        this.housing = housing;

        this.currentState = ClimateStateHelper.INSTANCE.absent();
        this.defaultState = AbsentClimateState.INSTANCE;
        this.targetedState = AbsentClimateState.INSTANCE;

        this.circular = true;
        this.addedToWorld = false;

        setRange(Config.habitatformerRange);
    }

    @Override
    public IClimateHousing getHousing() {
        return housing;
    }

    @Override
    public void update() {
        if (!addedToWorld) {
            Level level = housing.getWorldObj();
            BlockPos pos = housing.getCoordinates();

            defaultState = ClimateRoot.getInstance().getBiomeState(level, pos);

            if (!targetedState.isPresent()) {
                setCurrent(defaultState.copy());
                setTarget(defaultState);
            }

            IWorldClimateHolder worldClimate =
                    ClimateManager.climateRoot.getWorldClimate(level);

            worldClimate.updateTransformer(this);
            addedToWorld = true;
        }
    }

    /* Climate Holders */

    @Override
    public void removeTransformer() {
        addedToWorld = false;

        IWorldClimateHolder worldClimate =
                ClimateManager.climateRoot.getWorldClimate(housing.getWorldObj());

        worldClimate.removeTransformer(this);
    }

    /* Save and Load */

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        nbt.put(
                CURRENT_STATE_KEY,
                ClimateStateHelper.INSTANCE.writeToNBT(new CompoundTag(), currentState)
        );

        nbt.put(
                TARGETED_STATE_KEY,
                ClimateStateHelper.INSTANCE.writeToNBT(new CompoundTag(), targetedState)
        );

        nbt.putBoolean(CIRCULAR_KEY, circular);
        nbt.putInt(RANGE_KEY, range);

        return nbt;
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
        currentState = ClimateManager.stateHelper.create(
                nbt.getCompound(CURRENT_STATE_KEY)
        );

        targetedState = ClimateManager.stateHelper.create(
                nbt.getCompound(TARGETED_STATE_KEY)
        );

        circular = nbt.getBoolean(CIRCULAR_KEY);
        range = Mth.clamp(nbt.getInt(RANGE_KEY), 1, 16);

        onAreaChange(range, circular);
    }

    @Override
    public IClimateManipulatorBuilder createManipulator(ClimateType type) {
        return new ClimateManipulator.Builder()
                .setDefault(defaultState)
                .setCurrent(currentState)
                .setTarget(targetedState)
                .setChangeSupplier(housing::getChangeForState)
                .setType(type)
                .setOnFinish(this::setCurrent);
    }

    @Override
    public void writeData(PacketBufferForestry data) {
        data.writeClimateState(currentState);
        data.writeClimateState(targetedState);
        data.writeClimateState(defaultState);
        data.writeBoolean(circular);
        data.writeVarInt(range);
    }

    @Override
    public void readData(PacketBufferForestry data) throws IOException {
        currentState = data.readClimateState();
        targetedState = data.readClimateState();
        defaultState = data.readClimateState();
        circular = data.readBoolean();
        range = Mth.clamp(data.readVarInt(), 1, 16);

        onAreaChange(range, circular);
    }

    @Override
    public IClimateState getCurrent() {
        return currentState;
    }

    @Override
    public void setCurrent(IClimateState state) {
        state = ClimateStateHelper.INSTANCE.clamp(state.toImmutable());

        if (!state.equals(currentState)) {
            this.currentState = state;
            housing.markNetworkUpdate();

            if (addedToWorld) {
                IWorldClimateHolder worldClimate =
                        ClimateManager.climateRoot.getWorldClimate(getWorldObj());

                worldClimate.updateTransformer(this);
            }
        }
    }

    @Override
    public IClimateState getTarget() {
        return targetedState;
    }

    @Override
    public void setTarget(IClimateState target) {
        this.targetedState = ClimateStateHelper.INSTANCE.clamp(target.toImmutable());
        housing.markNetworkUpdate();
    }

    @Override
    public IClimateState getDefault() {
        return defaultState;
    }

    @Override
    public void setCircular(boolean value) {
        if (this.circular != value) {
            this.circular = value;
            onAreaChange(range, value);
            housing.markNetworkUpdate();

            if (addedToWorld) {
                IWorldClimateHolder worldClimate =
                        ClimateManager.climateRoot.getWorldClimate(getWorldObj());

                worldClimate.updateTransformer(this);
            }
        }
    }

    @Override
    public boolean isCircular() {
        return circular;
    }

    @Override
    public void setRange(int value) {
        int newRange = Mth.clamp(value, 1, 16);

        if (newRange != range) {
            this.range = newRange;
            onAreaChange(newRange, circular);
            housing.markNetworkUpdate();

            if (addedToWorld) {
                IWorldClimateHolder worldClimate =
                        ClimateManager.climateRoot.getWorldClimate(getWorldObj());

                worldClimate.updateTransformer(this);
            }
        }
    }

    private void onAreaChange(int range, boolean circular) {
        int previousArea = area;
        this.area = computeArea(range, circular);

        if (addedToWorld && area != previousArea) {
            int areaDelta = Math.abs(area - previousArea);
            float speedDelta = calculateSpeedModifier(areaDelta);

            IClimateState deltaState = currentState.subtract(defaultState);

            IClimateState scaledDelta = deltaState.multiply(
                    area > previousArea
                            ? 1.0F / speedDelta
                            : speedDelta
            );

            setCurrent(scaledDelta.add(defaultState));
        }
    }

    private static int computeArea(int range, boolean circular) {
        return circular
                ? Math.round(
                        (range + 0.5F)
                                * (range + 0.5F)
                                * 2.0F
                                * (float) Math.PI
                )
                : (range * 2 + 1) * (range * 2 + 1);
    }

    @Override
    public float getAreaModifier() {
        return calculateAreaModifier(area);
    }

    @Override
    public float getCostModifier() {
        return 1.0F + (getAreaModifier() * Config.habitatformerAreaCostModifier);
    }

    @Override
    public float getSpeedModifier() {
        return calculateSpeedModifier(area);
    }

    private static float calculateSpeedModifier(float area) {
        return 1.0F
                + (calculateAreaModifier(area) * Config.habitatformerAreaSpeedModifier);
    }

    private static float calculateAreaModifier(float area) {
        return area / 36.0F;
    }

    @Override
    public int getArea() {
        return area;
    }

    @Override
    public int getRange() {
        return range;
    }

    @Override
    public BlockPos getCoordinates() {
        return housing.getCoordinates();
    }

    @Override
    public Level getWorldObj() {
        return housing.getWorldObj();
    }
}
