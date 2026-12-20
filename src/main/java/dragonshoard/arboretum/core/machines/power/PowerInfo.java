package dragonshoard.arboretum.core.machines.power;

import dragonshoard.arboretum.api.core.INbtReadable;
import dragonshoard.arboretum.api.core.INbtWritable;
import net.minecraft.nbt.CompoundTag;

public class PowerInfo implements INbtReadable, INbtWritable {

    private float currentEnergy;
    private float maxEnergy;

    public PowerInfo(final IPoweredMachine machine, final float currentInput) {
        this.currentEnergy = 0.0f;
        this.maxEnergy = 0.0f;

        this.currentEnergy = (float) machine.getInterface().getEnergy(PowerSystem.RF);
        this.maxEnergy = (float) machine.getInterface().getCapacity(PowerSystem.RF);
    }

    public PowerInfo() {
        this.currentEnergy = 0.0f;
        this.maxEnergy = 0.0f;
    }

    public int getStoredEnergy() {
        return (int) this.currentEnergy;
    }

    public int getMaxEnergy() {
        return (int) this.maxEnergy;
    }

    @Override
    public void readFromNBT(final CompoundTag tag) {
        this.currentEnergy = tag.getInt("current");
        this.maxEnergy = tag.getInt("max");
    }

    @Override
    public CompoundTag writeToNBT(final CompoundTag tag) {
        tag.putInt("current", this.getStoredEnergy());
        tag.putInt("max", this.getMaxEnergy());

        return tag;
    }
}