package dragonshoard.arboretum.api.botany.genetics;

import dragonshoard.arboretum.api.botany.gardening.EnumAcidity;
import dragonshoard.arboretum.api.botany.gardening.EnumMoisture;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.genetics.EnumTolerance;
import dragonshoard.arboretum.api.genetics.IGenome;

public interface IFlowerGenome extends IGenome {
	@Override
	IAlleleFlowerSpecies getPrimary();

	@Override
	IAlleleFlowerSpecies getSecondary();

	IFlowerColor getPrimaryColor();

	IFlowerColor getSecondaryColor();

	IFlowerColor getStemColor();

	int getFertility();

	int getLifespan();

	IFlowerType getType();

	EnumTolerance getToleranceTemperature();

	EnumTolerance getToleranceMoisture();

	EnumTolerance getTolerancePH();

	float getAgeChance();

	float getSappiness();

	boolean canTolerate(EnumAcidity acidity);

	boolean canTolerate(EnumMoisture moisture);

	boolean canTolerate(EnumTemperature temperature);
}
