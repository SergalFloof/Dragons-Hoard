package dragonshoard.arboretum.core.machines.base;

import dragonshoard.arboretum.core.machines.power.IPoweredMachine;
import dragonshoard.arboretum.core.machines.power.PowerInfo;
import dragonshoard.arboretum.core.machines.power.PowerInterface;

public class DefaultPower implements IPoweredMachine {

    public static final DefaultPower INSTANCE = new DefaultPower();

    private DefaultPower() {
    }

    @Override
    public PowerInfo getPowerInfo() {
        return new PowerInfo();
    }

    @Override
    public PowerInterface getInterface() {
        return null;
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        return 0;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        return 0;
    }

    @Override
    public int getEnergyStored() {
        return 0;
    }

    @Override
    public int getMaxEnergyStored() {
        return 0;
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return false;
    }
}