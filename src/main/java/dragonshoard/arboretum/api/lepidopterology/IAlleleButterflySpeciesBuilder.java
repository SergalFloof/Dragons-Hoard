package dragonshoard.arboretum.api.lepidopterology;

import dragonshoard.arboretum.api.genetics.IAlleleSpeciesBuilder;

public interface IAlleleButterflySpeciesBuilder extends IAlleleSpeciesBuilder {

	@Override
	IAlleleButterflySpecies build();

	IAlleleButterflySpeciesBuilder setRarity(float rarity);

	IAlleleButterflySpeciesBuilder setFlightDistance(float flightDistance);

	IAlleleButterflySpeciesBuilder setNocturnal();
}
