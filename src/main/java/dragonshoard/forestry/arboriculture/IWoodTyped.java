package dragonshoard.forestry.arboriculture;

import java.util.Collection;

import dragonshoard.forestry.api.arboriculture.IWoodType;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;

public interface IWoodTyped {
	WoodBlockKind getBlockKind();

	boolean isFireproof();

	IWoodType getWoodType(int meta);

	Collection<? extends IWoodType> getWoodTypes();
}
