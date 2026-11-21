package dragonshoard.forestry.core.machines.power;

import dragonshoard.forestry.core.machines.errors.IErrorStateSource;

public interface IProcess extends IErrorStateSource {
	float getEnergyPerTick();

	String getTooltip();

	boolean isInProgress();

	ProcessInfo getInfo();
}
