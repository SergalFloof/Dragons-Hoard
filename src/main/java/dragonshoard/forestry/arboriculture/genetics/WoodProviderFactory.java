package dragonshoard.forestry.arboriculture.genetics;

import dragonshoard.forestry.api.arboriculture.EnumForestryWoodType;
import dragonshoard.forestry.api.arboriculture.EnumVanillaWoodType;
import dragonshoard.forestry.api.arboriculture.IWoodProvider;
import dragonshoard.forestry.api.arboriculture.IWoodType;

@Deprecated
public class WoodProviderFactory {
	public static IWoodProvider create(IWoodType woodType) {
		if (woodType instanceof EnumVanillaWoodType) {
			return new WoodProviderVanilla((EnumVanillaWoodType) woodType);
		} else if (woodType instanceof EnumForestryWoodType) {
			return new WoodProvider((EnumForestryWoodType) woodType);
		} else {
			throw new IllegalArgumentException("Unknown wood type: " + woodType);
		}
	}
}
