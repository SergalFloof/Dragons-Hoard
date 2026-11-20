package dragonshoard.forestry.api.genetics.acclimatiser;

import dragonshoard.forestry.api.genetics.IChromosomeType;

public interface IAcclimatiserManager {
	void addTolerance(final IChromosomeType chromosome, final IToleranceType type);

	IToleranceType getTemperatureToleranceType();

	IToleranceType getHumidityToleranceType();
}
