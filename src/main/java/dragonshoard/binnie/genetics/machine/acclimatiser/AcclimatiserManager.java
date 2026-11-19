package dragonshoard.binnie.genetics.machine.acclimatiser;

import dragonshoard.binnie.genetics.api.acclimatiser.IAcclimatiserManager;
import dragonshoard.binnie.genetics.api.acclimatiser.IToleranceType;
import dragonshoard.forestry.api.genetics.IChromosomeType;

public class AcclimatiserManager implements IAcclimatiserManager {
	@Override
	public void addTolerance(IChromosomeType chromosome, IToleranceType type) {
		Acclimatiser.addTolerance(chromosome, type);
	}

	@Override
	public IToleranceType getTemperatureToleranceType() {
		return ToleranceType.Temperature;
	}

	@Override
	public IToleranceType getHumidityToleranceType() {
		return ToleranceType.Humidity;
	}
}
