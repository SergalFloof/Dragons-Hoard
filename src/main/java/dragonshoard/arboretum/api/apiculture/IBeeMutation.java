package dragonshoard.arboretum.api.apiculture;

import dragonshoard.arboretum.api.genetics.IMutation;

public interface IBeeMutation extends IMutation {

	@Override
	IBeeRoot getRoot();

	/**
	 * @return float representing the chance for mutation to occur. note that this is 0 - 100 based, since it was an integer previously!
	 */
	float getChance(IBeeHousing housing, IAlleleBeeSpecies allele0, IAlleleBeeSpecies allele1, IBeeGenome genome0, IBeeGenome genome1);
}
