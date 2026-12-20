
package dragonshoard.arboretum.genetics.machine.acclimatiser;

import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.acclimatiser.IAcclimatiserManager;
import dragonshoard.arboretum.api.genetics.acclimatiser.IToleranceType;

public class AcclimatiserManager implements IAcclimatiserManager {

    @Override
    public void addTolerance(
            final IChromosomeType chromosome,
            final IToleranceType type
    ) {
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
