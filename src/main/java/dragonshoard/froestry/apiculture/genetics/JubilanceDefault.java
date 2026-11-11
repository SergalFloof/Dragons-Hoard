package forestry.apiculture.genetics;

import forestry.api.apiculture.IAlleleBeeSpecies;
import forestry.api.apiculture.IBeeGenome;
import forestry.api.apiculture.IBeeHousing;
import forestry.api.apiculture.IJubilanceProvider;
import forestry.api.core.EnumHumidity;
import forestry.api.core.EnumTemperature;

public class JubilanceDefault implements IJubilanceProvider {

	public static final JubilanceDefault instance = new JubilanceDefault();

	protected JubilanceDefault() {

	}

	@Override
	public boolean isJubilant(IAlleleBeeSpecies species, IBeeGenome genome, IBeeHousing housing) {
		EnumTemperature temperature = housing.getTemperature();
		EnumHumidity humidity = housing.getHumidity();

		return temperature == species.getTemperature() && humidity == species.getHumidity();
	}

}
