package dragonshoard.arboretum.core.machines.power;

import dragonshoard.arboretum.core.machines.errors.IErrorStateSource;

public interface IProcess extends IErrorStateSource {
	float getEnergyPerTick();

	String getTooltip();

	boolean isInProgress();

	ProcessInfo getInfo();
}
