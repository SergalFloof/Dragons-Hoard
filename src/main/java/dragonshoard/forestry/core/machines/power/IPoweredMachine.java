package dragonshoard.forestry.core.machines.power;

import net.minecraftforge.energy.IEnergyStorage;

public interface IPoweredMachine extends IEnergyStorage {

    PowerInfo getPowerInfo();

    PowerInterface getInterface();
}