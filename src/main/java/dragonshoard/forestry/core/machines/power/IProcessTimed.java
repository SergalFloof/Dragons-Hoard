package dragonshoard.forestry.core.machines.power;

import dragonshoard.forestry.core.machines.errors.IErrorStateSource;

interface IProcessTimed extends IProcess, IErrorStateSource {
	int getProcessLength();

	int getProcessEnergy();

	float getProgress();

	float getProgressPerTick();
}
