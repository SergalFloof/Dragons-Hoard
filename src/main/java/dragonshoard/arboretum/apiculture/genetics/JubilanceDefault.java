package dragonshoard.arboretum.apiculture.genetics;

import dragonshoard.arboretum.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IJubilanceProvider;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;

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
