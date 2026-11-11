package forestry.arboriculture;

import java.util.Collection;

import forestry.api.arboriculture.IWoodType;
import forestry.api.arboriculture.WoodBlockKind;

public interface IWoodTyped {
	WoodBlockKind getBlockKind();

	boolean isFireproof();

	IWoodType getWoodType(int meta);

	Collection<? extends IWoodType> getWoodTypes();
}
