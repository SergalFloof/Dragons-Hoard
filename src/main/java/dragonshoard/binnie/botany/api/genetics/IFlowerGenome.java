package dragonshoard.binnie.botany.api.genetics;

import dragonshoard.binnie.botany.api.gardening.EnumAcidity;
import dragonshoard.binnie.botany.api.gardening.EnumMoisture;
import dragonshoard.forestry.api.core.EnumTemperature;
import dragonshoard.forestry.api.genetics.EnumTolerance;
import dragonshoard.forestry.api.genetics.IGenome;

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
