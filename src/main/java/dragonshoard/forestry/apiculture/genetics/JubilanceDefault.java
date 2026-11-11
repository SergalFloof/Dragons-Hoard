package dragonshoard.forestry.apiculture.genetics;

import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.apiculture.IJubilanceProvider;
import dragonshoard.forestry.api.core.EnumHumidity;
import dragonshoard.forestry.api.core.EnumTemperature;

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
