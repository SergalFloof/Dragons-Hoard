
package dragonshoard.misc.pump.tile;

import dragonshoard.api.tiles.IDebuggable;
import dragonshoard.core.config.BCCoreConfig;
import dragonshoard.core.tile.TileBC_Neptune;
import dragonshoard.temp.BCFactoryBlocks;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;

public abstract class TileMiner extends TileBC_Neptune
        implements IDebuggable {

    protected static final int ENERGY_CAPACITY = 500_000;

    protected final EnergyStorage energyStorage =
            new EnergyStorage(ENERGY_CAPACITY, 2_000, 0) {
                @Override
                public boolean canExtract() {
                    return false;
                }
            };

    private final IEnergyStorage externalEnergyStorage =
            new IEnergyStorage() {
                @Override
                public int receiveEnergy(int maxReceive, boolean simulate) {
                    return energyStorage.receiveEnergy(maxReceive, simulate);
                }

                @Override
                public int extractEnergy(int maxExtract, boolean simulate) {
                    return 0;
                }

                @Override
                public int getEnergyStored() {
                    return energyStorage.getEnergyStored();
                }

                @Override
                public int getMaxEnergyStored() {
                    return energyStorage.getMaxEnergyStored();
                }

                @Override
                public boolean canExtract() {
                    return false;
                }

                @Override
                public boolean canReceive() {
                    return true;
                }
            };

    private LazyOptional<IEnergyStorage> energyCapability =
            LazyOptional.of(() -> externalEnergyStorage);

    protected int progress;
    protected BlockPos currentPos;

    private int wantedLength;
    private double currentLength;
    private double lastLength;

    protected boolean isComplete;

    protected TileMiner(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);
    }

    protected abstract void mine();

    /**
     * Called by the pump's block-entity ticker.
     */
    public void tick() {
        if (level == null) {
            return;
        }

        if (level.isClientSide) {
            lastLength = currentLength;

            if (Math.abs(wantedLength - currentLength) <= 0.01D) {
                currentLength = wantedLength;
            } else {
                currentLength += (wantedLength - currentLength) / 7.0D;
            }

            return;
        }

        mine();
    }

    @Override
    public void onLoad() {
        super.onLoad();

        if (level != null && !level.isClientSide) {
            level.random.nextInt(10);
        }
    }

    @Override
    public void onRemove() {
        super.onRemove();

        if (level == null || level.isClientSide) {
            return;
        }

        removeTubeColumn();
    }

    private void removeTubeColumn() {
        int maxDepth = BCCoreConfig.miningMaxDepth;

        for (int y = worldPosition.getY() - 1;
                y > worldPosition.getY() - maxDepth;
                y--) {

            BlockPos tubePos = new BlockPos(
                    worldPosition.getX(),
                    y,
                    worldPosition.getZ()
            );

            if (level.getBlockState(tubePos)
                    .is(BCFactoryBlocks.tube)) {
                level.removeBlock(tubePos, false);
            } else {
                break;
            }
        }
    }

    protected void updateLength() {
        if (level == null || level.isClientSide) {
            return;
        }

        BlockPos target = getTargetPos();

        int newY = target != null
                ? target.getY()
                : worldPosition.getY();

        int newLength = worldPosition.getY() - newY;

        if (newLength == wantedLength) {
            return;
        }

        removeTubeColumn();

        for (int y = worldPosition.getY() - 1; y > newY; y--) {
            BlockPos tubePos = new BlockPos(
                    worldPosition.getX(),
                    y,
                    worldPosition.getZ()
            );

            level.setBlock(
                    tubePos,
                    BCFactoryBlocks.tube.defaultBlockState(),
                    3
            );
        }

        wantedLength = newLength;
        currentLength = newLength;
        lastLength = newLength;

        setChanged();
        syncMinerData();
    }

    protected BlockPos getTargetPos() {
        return currentPos;
    }

    public double getLength(float partialTicks) {
        if (partialTicks <= 0.0F) {
            return lastLength;
        }

        if (partialTicks >= 1.0F) {
            return currentLength;
        }

        return lastLength * (1.0D - partialTicks)
                + currentLength * partialTicks;
    }

    public boolean isComplete() {
        return level != null && level.isClientSide
                ? isComplete
                : currentPos == null;
    }

    protected int consumeEnergy(int amount) {
        return energyStorage.extractEnergy(amount, false);
    }

    protected boolean hasEnergy(int amount) {
        return energyStorage.getEnergyStored() >= amount;
    }

    public float getPercentFilledForRender() {
        return energyStorage.getEnergyStored()
                / (float) energyStorage.getMaxEnergyStored();
    }

    public int getEnergyStored() {
        return energyStorage.getEnergyStored();
    }

    public int getMaxEnergyStored() {
        return energyStorage.getMaxEnergyStored();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putInt("progress", progress);
        tag.putInt("wantedLength", wantedLength);
        tag.put("energy", energyStorage.serializeNBT());

        if (currentPos != null) {
            tag.putLong("currentPos", currentPos.asLong());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        progress = tag.getInt("progress");
        wantedLength = tag.getInt("wantedLength");

        currentLength = wantedLength;
        lastLength = wantedLength;

        if (tag.contains("currentPos")) {
            currentPos = BlockPos.of(tag.getLong("currentPos"));
        } else {
            currentPos = null;
        }

        if (tag.contains("energy", CompoundTag.TAG_COMPOUND)) {
            energyStorage.deserializeNBT(tag.get("energy"));
        }

        // Retain old pump battery data as a one-time energy conversion.
        if (!tag.contains("energy")
                && tag.contains("battery", CompoundTag.TAG_COMPOUND)) {
            CompoundTag oldBattery = tag.getCompound("battery");
            int oldEnergy = oldBattery.getInt("energy");

            energyStorage.receiveEnergy(
                    Math.max(0, oldEnergy * 100),
                    false
            );
        }
    }

    private void syncMinerData() {
        if (level == null || level.isClientSide) {
            return;
        }

        BlockState state = getBlockState();

        level.sendBlockUpdated(
                worldPosition,
                state,
                state,
                3
        );
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();

        tag.putInt("wantedLength", wantedLength);
        tag.putBoolean("isComplete", isComplete());

        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        super.handleUpdateTag(tag);

        wantedLength = tag.getInt("wantedLength");
        currentLength = wantedLength;
        lastLength = wantedLength;
        isComplete = tag.getBoolean("isComplete");
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            Direction side
    ) {
        if (capability == ForgeCapabilities.ENERGY) {
            return energyCapability.cast();
        }

        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        energyCapability.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        energyCapability =
                LazyOptional.of(() -> externalEnergyStorage);
    }

    @Override
    public void getDebugInfo(
            List<String> left,
            List<String> right,
            Direction side
    ) {
        left.add("energy = " + getEnergyStored()
                + "/" + getMaxEnergyStored());
        left.add("current = " + currentPos);
        left.add("wantedLength = " + wantedLength);
        left.add("currentLength = " + currentLength);
        left.add("lastLength = " + lastLength);
        left.add("isComplete = " + isComplete());
        left.add("progress = " + progress);
    }
}
