package dragonshoard.forestry.api.botany.genetics;

import dragonshoard.forestry.api.botany.gardening.EnumAcidity;
import dragonshoard.forestry.api.botany.gardening.EnumMoisture;
import dragonshoard.forestry.api.genetics.IAlleleSpeciesBuilder;

public interface IAlleleFlowerSpeciesBuilder extends IAlleleSpeciesBuilder {
	@Override
	IAlleleFlowerSpecies build();

	IAlleleFlowerSpeciesBuilder setPH(EnumAcidity acidity);

	IAlleleFlowerSpeciesBuilder setMoisture(EnumMoisture moisture);
}
