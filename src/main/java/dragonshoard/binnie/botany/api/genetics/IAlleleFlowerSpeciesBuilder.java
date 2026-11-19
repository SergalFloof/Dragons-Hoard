package dragonshoard.binnie.botany.api.genetics;

import dragonshoard.binnie.botany.api.gardening.EnumAcidity;
import dragonshoard.binnie.botany.api.gardening.EnumMoisture;
import dragonshoard.forestry.api.genetics.IAlleleSpeciesBuilder;

public interface IAlleleFlowerSpeciesBuilder extends IAlleleSpeciesBuilder {
	@Override
	IAlleleFlowerSpecies build();

	IAlleleFlowerSpeciesBuilder setPH(EnumAcidity acidity);

	IAlleleFlowerSpeciesBuilder setMoisture(EnumMoisture moisture);
}
