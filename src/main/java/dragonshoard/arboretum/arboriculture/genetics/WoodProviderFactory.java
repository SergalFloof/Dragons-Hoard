package dragonshoard.arboretum.arboriculture.genetics;

import dragonshoard.arboretum.api.arboriculture.EnumForestryWoodType;
import dragonshoard.arboretum.api.arboriculture.EnumVanillaWoodType;
import dragonshoard.arboretum.api.arboriculture.IWoodProvider;
import dragonshoard.arboretum.api.arboriculture.IWoodType;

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
