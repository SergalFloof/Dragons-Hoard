package dragonshoard.arboretum.arboriculture;

import java.util.Collection;

import dragonshoard.arboretum.api.arboriculture.IWoodType;
import dragonshoard.arboretum.api.arboriculture.WoodBlockKind;

public interface IWoodTyped {
	WoodBlockKind getBlockKind();

	boolean isFireproof();

	IWoodType getWoodType(int meta);

	Collection<? extends IWoodType> getWoodTypes();
}
