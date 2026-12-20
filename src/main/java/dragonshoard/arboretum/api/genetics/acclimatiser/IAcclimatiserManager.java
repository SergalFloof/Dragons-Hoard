package dragonshoard.arboretum.api.genetics.acclimatiser;

import dragonshoard.arboretum.api.genetics.IChromosomeType;

public interface IAcclimatiserManager {
	void addTolerance(final IChromosomeType chromosome, final IToleranceType type);

	IToleranceType getTemperatureToleranceType();

	IToleranceType getHumidityToleranceType();
}
