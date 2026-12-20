package dragonshoard.arboretum.api.genetics.analyst;

import dragonshoard.arboretum.api.genetics.EnumTolerance;
import dragonshoard.arboretum.api.genetics.IIndividual;

public interface IClimatePlugin<T extends IIndividual> {
	EnumTolerance getTemperatureTolerance(T individual);

	EnumTolerance getHumidityTolerance(T individual);

	boolean showHumiditySection();
}
