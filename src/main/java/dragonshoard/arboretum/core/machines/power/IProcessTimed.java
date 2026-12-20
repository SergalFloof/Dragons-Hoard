package dragonshoard.arboretum.core.machines.power;

import dragonshoard.arboretum.core.machines.errors.IErrorStateSource;

interface IProcessTimed extends IProcess, IErrorStateSource {
	int getProcessLength();

	int getProcessEnergy();

	float getProgress();

	float getProgressPerTick();
}
