package dragonshoard.arboretum.core.machines.power;

import dragonshoard.arboretum.core.machines.IMachine;
import net.minecraft.nbt.CompoundTag;

public abstract class ComponentProcess extends ComponentProcessIndefinate implements IProcessTimed {

    private float progressAmount;

    public ComponentProcess(IMachine machine) {
        super(machine, 0.0f);
        this.progressAmount = 0.0f;
    }

    @Override
    public float getEnergyPerTick() {
        return this.getProcessEnergy() / (float) this.getProcessLength();
    }

    @Override
    public float getProgressPerTick() {
        return 100.0f / this.getProcessLength();
    }

    @Override
    protected void onStartTask() {
        this.progressAmount += 0.01f;
    }

    @Override
    protected void onCancelTask() {
        this.progressAmount = 0.0f;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (this.progressAmount >= 100.0f) {
            this.onFinishTask();
            this.progressAmount = 0.0f;
        }
    }

    public void alterProgress(float amount) {
        this.progressAmount += amount;
    }

    @Override
    protected void progressTick() {
        super.progressTick();
        this.alterProgress(this.getProgressPerTick());
    }

    @Override
    public boolean inProgress() {
        return this.progressAmount > 0.0f;
    }

    @Override
    public float getProgress() {
        return this.progressAmount;
    }

    public void setProgress(float progress) {
        this.progressAmount = progress;
    }

    protected void onFinishTask() {
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
        super.readFromNBT(nbt);
        this.progressAmount = nbt.getFloat("progress");
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        nbt = super.writeToNBT(nbt);
        nbt.putFloat("progress", this.progressAmount);
        return nbt;
    }

    @Override
    public abstract int getProcessLength();

    @Override
    public abstract int getProcessEnergy();
}