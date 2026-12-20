package dragonshoard.arboretum.core.machines.power;

import net.minecraft.nbt.CompoundTag;

import java.util.LinkedList;

import dragonshoard.arboretum.core.machines.IMachine;
import dragonshoard.arboretum.core.machines.MachineComponent;

public class ComponentPowerReceptor extends MachineComponent implements IPoweredMachine {

    private static final int INPUT_AVERAGE_TICKS = 20;

    private final float previousPower;
    private final LinkedList<Float> inputs;
    private final PowerInterface container;

    public ComponentPowerReceptor(IMachine machine) {
        this(machine, 1000);
    }

    public ComponentPowerReceptor(IMachine machine, int storage) {
        super(machine);

        this.previousPower = 0.0f;
        this.inputs = new LinkedList<>();
        this.container = new PowerInterface(storage);
    }

    public static int getInputAverageTicks() {
        return INPUT_AVERAGE_TICKS;
    }

    @Override
    public void readFromNBT(CompoundTag compound) {
        super.readFromNBT(compound);
        this.container.readFromNBT(compound);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag compound) {
        compound = super.writeToNBT(compound);
        this.container.writeToNBT(compound);
        return compound;
    }

    @Override
    public PowerInfo getPowerInfo() {
        return new PowerInfo(this, 0.0f);
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        int received = (int) this.container.addEnergy(
                PowerSystem.RF,
                maxReceive,
                !simulate
        );

        if (!simulate && received > 0) {
            getMachine().markDirty();
        }

        return received;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        int extracted = this.container.useEnergy(maxExtract, simulate);

        if (!simulate && extracted > 0) {
            getMachine().markDirty();
        }

        return extracted;
    }

    @Override
    public int getEnergyStored() {
        return (int) this.container.getEnergy(PowerSystem.RF);
    }

    @Override
    public int getMaxEnergyStored() {
        return (int) this.container.getCapacity(PowerSystem.RF);
    }

    @Override
    public boolean canReceive() {
        return acceptsPowerSystem(PowerSystem.RF);
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public PowerInterface getInterface() {
        return this.container;
    }

    private boolean acceptsPowerSystem(PowerSystem system) {
        return true;
    }

    public float getPreviousPower() {
        return previousPower;
    }

    public LinkedList<Float> getInputs() {
        return inputs;
    }
}