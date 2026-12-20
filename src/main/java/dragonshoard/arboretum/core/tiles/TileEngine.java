
package dragonshoard.arboretum.core.tiles;

import java.io.IOException;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.core.blocks.BlockBase;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.network.IStreamableGui;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.packets.PacketActiveUpdate;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.arboretum.energy.EnergyHelper;
import dragonshoard.arboretum.energy.EnergyManager;
import dragonshoard.core.energy.EnergyTransferMode;
import dragonshoard.core.world.IActivatable;

public abstract class TileEngine extends TileBase implements IActivatable, IStreamableGui {

    private static final int CANT_SEND_ENERGY_TIME = 20;

    private boolean active = false;
    private int cantSendEnergyCountdown = CANT_SEND_ENERGY_TIME;

    /**
     * Indicates whether the piston is receding from or approaching the
     * combustion chamber.
     */
    public int stagePiston = 0;

    /**
     * Piston speed as supplied by the server.
     */
    public float pistonSpeedServer = 0;

    protected int currentOutput = 0;
    protected int heat;
    protected final int maxHeat;
    protected boolean forceCooldown = false;
    public float progress;

    protected final EnergyManager energyManager;
    private final String hintKey;

    protected TileEngine(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            String hintKey,
            int maxHeat,
            int maxEnergy
    ) {
        super(type, pos, state);

        this.hintKey = hintKey;
        this.maxHeat = maxHeat;
        this.energyManager = new EnergyManager(2000, maxEnergy);

        energyManager.setExternalMode(EnergyTransferMode.EXTRACT);
        energyManager.setChangeHandler(energy -> {
            setChanged();

            Level level = getLevel();

            if (level != null) {
                level.updateNeighbourForOutputSignal(
                        getBlockPos(),
                        getBlockState().getBlock()
                );
            }
        });
    }

    public String getHintKey() {
        return hintKey;
    }

    protected void addHeat(int amount) {
        heat += amount;

        if (heat > maxHeat) {
            heat = maxHeat;
        }
    }

    protected abstract int dissipateHeat();

    protected abstract int generateHeat();

    protected boolean mayBurn() {
        return !forceCooldown;
    }

    protected abstract void burn();

    @Override
    public void updateClientSide() {
        if (stagePiston != 0) {
            progress += pistonSpeedServer;

            if (progress > 1) {
                stagePiston = 0;
                progress = 0;
            }
        } else if (active) {
            stagePiston = 1;
        }
    }

    @Override
    protected void updateServerSide() {
        Level level = getLevel();

        if (level == null) {
            return;
        }

        TemperatureState energyState = getTemperatureState();

        if (energyState == TemperatureState.MELTING && heat > 0) {
            forceCooldown = true;
        } else if (forceCooldown && heat <= 0) {
            forceCooldown = false;
        }

        IErrorLogic errorLogic = getErrorLogic();
        errorLogic.setCondition(forceCooldown, EnumErrorCode.FORCED_COOLDOWN);

        boolean enabledRedstone = isRedstoneActivated();
        errorLogic.setCondition(!enabledRedstone, EnumErrorCode.NO_REDSTONE);

        // Determine the targeted tile.
        BlockState blockState = level.getBlockState(getBlockPos());
        Direction facing = blockState.getValue(BlockBase.FACING);

        BlockPos targetPos = getBlockPos().relative(facing);
        BlockEntity targetTile = level.getBlockEntity(targetPos);

        float newPistonSpeed = getPistonSpeed();

        if (newPistonSpeed != pistonSpeedServer) {
            pistonSpeedServer = newPistonSpeed;
            setNeedsNetworkUpdate();
        }

        if (stagePiston != 0) {
            progress += pistonSpeedServer;

            EnergyHelper.sendEnergy(energyManager, facing, targetTile);

            if (progress > 0.25F && stagePiston == 1) {
                stagePiston = 2;
            } else if (progress >= 0.5F) {
                progress = 0;
                stagePiston = 0;
            }
        } else if (enabledRedstone
                && EnergyHelper.isEnergyReceiverOrEngine(facing.getOpposite(), targetTile)) {

            if (EnergyHelper.canSendEnergy(energyManager, facing, targetTile)) {
                stagePiston = 1;
                setActive(true);
                cantSendEnergyCountdown = CANT_SEND_ENERGY_TIME;
            } else if (isActive()) {
                cantSendEnergyCountdown--;

                if (cantSendEnergyCountdown <= 0) {
                    setActive(false);
                }
            }
        } else {
            setActive(false);
        }

        dissipateHeat();
        generateHeat();

        // Now let's fire up the engine.
        if (mayBurn()) {
            burn();
        } else {
            energyManager.drainEnergy(20);
            level.updateNeighbourForOutputSignal(
                    getBlockPos(),
                    getBlockState().getBlock()
            );
        }
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void setActive(boolean active) {
        if (this.active == active) {
            return;
        }

        this.active = active;

        Level level = getLevel();

        if (level != null && !level.isClientSide) {
            NetworkUtil.sendNetworkPacket(
                    new PacketActiveUpdate(this),
                    getBlockPos(),
                    level
            );
        }
    }

    // State information

    protected double getHeatLevel() {
        return (double) heat / (double) maxHeat;
    }

    protected abstract boolean isBurning();

    public int getBurnTimeRemainingScaled(int scale) {
        return 0;
    }

    public boolean hasFuelMin(float percentage) {
        return false;
    }

    public int getCurrentOutput() {
        if (isBurning() && isRedstoneActivated()) {
            return currentOutput;
        }

        return 0;
    }

    public int getHeat() {
        return heat;
    }

    /**
     * Returns the current energy state of the engine.
     */
    public TemperatureState getTemperatureState() {
        return TemperatureState.getState(heat, maxHeat);
    }

    protected float getPistonSpeed() {
        return switch (getTemperatureState()) {
            case COOL -> 0.03F;
            case WARMED_UP -> 0.04F;
            case OPERATING_TEMPERATURE -> 0.05F;
            case RUNNING_HOT -> 0.06F;
            case OVERHEATING -> 0.07F;
            case MELTING -> Constants.ENGINE_PISTON_SPEED_MAX;
            default -> 0;
        };
    }

    // Saving and loading

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        energyManager.writeToNBT(tag);

        tag.putInt("EngineHeat", heat);
        tag.putFloat("EngineProgress", progress);
        tag.putBoolean("ForceCooldown", forceCooldown);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        energyManager.readFromNBT(tag);

        heat = tag.getInt("EngineHeat");
        progress = tag.getFloat("EngineProgress");
        forceCooldown = tag.getBoolean("ForceCooldown");
    }

    // Network

    @Override
    public void writeData(PacketBufferForestry data) {
        super.writeData(data);

        data.writeBoolean(active);
        data.writeInt(heat);
        data.writeFloat(pistonSpeedServer);

        energyManager.writeData(data);
    }

    @Override
    public void readData(PacketBufferForestry data) {
        super.readData(data);

        active = data.readBoolean();
        heat = data.readInt();
        pistonSpeedServer = data.readFloat();

        energyManager.readData(data);
    }

    @Override
    public void writeGuiData(PacketBufferForestry data) {
        data.writeInt(currentOutput);
        data.writeInt(heat);
        data.writeBoolean(forceCooldown);

        energyManager.writeData(data);
    }

    @Override
    public void readGuiData(PacketBufferForestry data) throws IOException {
        currentOutput = data.readInt();
        heat = data.readInt();
        forceCooldown = data.readBoolean();

        energyManager.readData(data);
    }

    public EnergyManager getEnergyManager() {
        return energyManager;
    }

    // Capabilities

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction side) {

        if (side == getFacing() && capability == ForgeCapabilities.ENERGY) {
            return LazyOptional.of(() -> {
                IEnergyStorage storage = energyManager.getCapability(ForgeCapabilities.ENERGY);
                return storage;
            }).cast();
        }

        return super.getCapability(capability, side);
    }
}
