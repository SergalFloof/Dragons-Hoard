
package dragonshoard.core.power;

import net.minecraft.nbt.CompoundTag;

import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;

/**
 * Shared internal power storage for machines.
 *
 * Machines consume energy internally. External connections can
 * insert energy but cannot extract it.
 */
public class MachinePower extends EnergyStorage {

    private final Runnable changeHandler;

    private final IEnergyStorage externalStorage =
            new IEnergyStorage() {

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            return MachinePower.this.receiveEnergy(maxReceive, simulate);
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            return 0;
        }

        @Override
        public int getEnergyStored() {
            return MachinePower.this.getEnergyStored();
        }

        @Override
        public int getMaxEnergyStored() {
            return MachinePower.this.getMaxEnergyStored();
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

    public MachinePower(
            int capacity,
            int maxReceive,
            Runnable changeHandler
    ) {
        super(capacity, maxReceive, 0);
        this.changeHandler = changeHandler;
    }

    /**
     * Internal machine consumption.
     */
    public int consume(int amount) {
        if (amount <= 0) {
            return 0;
        }

        int consumed = super.extractEnergy(amount, false);

        if (consumed > 0) {
            changed();
        }

        return consumed;
    }

    /**
     * Internal energy check.
     */
    public boolean hasEnergy(int amount) {
        return getEnergyStored() >= amount;
    }

    /**
     * External Forge Energy input.
     */
    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        int received = super.receiveEnergy(maxReceive, simulate);

        if (received > 0 && !simulate) {
            changed();
        }

        return received;
    }

    /**
     * Capability exposed to neighboring blocks.
     */
    public IEnergyStorage getExternalStorage() {
        return externalStorage;
    }

    public void save(CompoundTag tag, String key) {
        tag.put(key, serializeNBT());
    }

    public void load(CompoundTag tag, String key) {
        if (tag.contains(key, CompoundTag.TAG_COMPOUND)) {
            deserializeNBT(tag.getCompound(key));
        }
    }

    private void changed() {
        if (changeHandler != null) {
            changeHandler.run();
        }
    }
}
