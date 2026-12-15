package dragonshoard.forestry.core.machines.power;


import dragonshoard.forestry.core.machines.IMachine;
import dragonshoard.forestry.core.machines.MachineComponent;
import dragonshoard.forestry.core.machines.errors.MachineErrorCode;
import dragonshoard.forestry.core.machines.errors.ErrorState;
import dragonshoard.forestry.core.machines.network.INetwork;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.nbt.CompoundTag;

import javax.annotation.Nullable;

public abstract class ComponentProcessIndefinate extends MachineComponent
        implements IProcess, INetwork.TilePacketSync {

    private final int clientEnergyPerSecond;
    private int clientInProgress;
    private float energyPerTick;
    private boolean inProgress;
    private float actionPauseProcess;
    private float actionCancelTask;

    public ComponentProcessIndefinate(IMachine machine, float energyPerTick) {
        super(machine);

        this.actionPauseProcess = 0.0f;
        this.actionCancelTask = 0.0f;
        this.clientEnergyPerSecond = 0;
        this.energyPerTick = energyPerTick;
    }

    @Override
    public void syncFromNBT(CompoundTag nbt) {
        this.inProgress = nbt.getBoolean("progress");
    }

    @Override
    public void syncToNBT(CompoundTag nbt) {
        nbt.putBoolean("progress", this.inProgress);
    }

    protected final IPoweredMachine getPower() {
        return this.getMachine().getInterface(IPoweredMachine.class);
    }

    @Override
    public float getEnergyPerTick() {
        return this.energyPerTick;
    }

    @Override
    public void onUpdate() {
        if (this.canWork() == null) {
            if (!this.isInProgress() && this.canProgress() == null) {
                this.onStartTask();
            } else if (this.canProgress() == null) {
                this.progressTick();
                this.onTickTask();
            }
        } else if (this.isInProgress()) {
            this.onCancelTask();
        }

        if (this.actionPauseProcess > 0.0f) {
            --this.actionPauseProcess;
        }

        if (this.actionCancelTask > 0.0f) {
            --this.actionCancelTask;
        }

        super.onUpdate();

        if (this.inProgress != this.inProgress()) {
            this.inProgress = this.inProgress();
            this.getUtil().refreshBlock();
        }
    }

    protected void progressTick() {
        this.getPower().getInterface().useEnergy(
                PowerSystem.RF,
                this.getEnergyPerTick(),
                false
        );
    }

    @Override
    @Nullable
    public ErrorState canWork() {
        if (this.actionCancelTask == 0.0f) {
            return null;
        }

        return new ErrorState(MachineErrorCode.TASK_CANCELLED);
    }

    @Override
    @Nullable
    public ErrorState canProgress() {
        if (this.actionPauseProcess != 0.0f) {
            return new ErrorState(MachineErrorCode.TASK_PAUSED);
        }

        if (this.getPower().getInterface().getEnergy(PowerSystem.RF)
                < this.getEnergyPerTick()) {
            return new ErrorState(MachineErrorCode.INSUFFICIENT_POWER);
        }

        return null;
    }

    @Override
    public final boolean isInProgress() {
        return this.inProgress;
    }

    protected abstract boolean inProgress();

    protected void onCancelTask() {
    }

    protected void onStartTask() {
    }

    protected void onTickTask() {
    }

    @Override
    public String getTooltip() {
        return Translator.translateToLocal("dragonshoard.forestry.machine.tooltips.processing");
    }

    @Override
    public final ProcessInfo getInfo() {
        return new ProcessInfo(this);
    }
}
