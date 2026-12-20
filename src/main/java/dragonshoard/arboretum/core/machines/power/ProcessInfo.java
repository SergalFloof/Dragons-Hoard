package dragonshoard.arboretum.core.machines.power;

import dragonshoard.arboretum.api.core.INbtReadable;
import dragonshoard.arboretum.api.core.INbtWritable;
import net.minecraft.nbt.CompoundTag;

public class ProcessInfo implements INbtReadable, INbtWritable {

    private float currentProgress;
    private int processEnergy;
    private int processTime;
    private float energyPerTick;

    public ProcessInfo(final IProcess process) {
        this.currentProgress = 0.0f;
        this.processEnergy = 0;
        this.processTime = 0;
        this.energyPerTick = 0.0f;

        this.energyPerTick = process.getEnergyPerTick();

        if (process instanceof IProcessTimed time) {
            this.currentProgress = time.getProgress();
            this.processEnergy = time.getProcessEnergy();
            this.processTime = time.getProcessLength();
        } else {
            this.currentProgress = process.isInProgress() ? 100.0f : 0.0f;
        }
    }

    public ProcessInfo() {
        this.currentProgress = 0.0f;
        this.processEnergy = 0;
        this.processTime = 0;
        this.energyPerTick = 0.0f;
    }

    public float getCurrentProgress() {
        return this.currentProgress;
    }

    public int getProcessEnergy() {
        return this.processEnergy;
    }

    public int getProcessTime() {
        return this.processTime;
    }

    public float getEnergyPerTick() {
        return this.energyPerTick;
    }

    @Override
    public void readFromNBT(final CompoundTag tag) {
        this.energyPerTick = tag.getFloat("ept");
        this.processEnergy = tag.getInt("e");
        this.processTime = tag.getInt("t");
        this.currentProgress = tag.getFloat("p");
    }

    @Override
    public CompoundTag writeToNBT(final CompoundTag tag) {
        tag.putFloat("ept", this.energyPerTick);
        tag.putFloat("p", this.currentProgress);
        tag.putInt("e", this.processEnergy);
        tag.putInt("t", this.processTime);

        return tag;
    }
}