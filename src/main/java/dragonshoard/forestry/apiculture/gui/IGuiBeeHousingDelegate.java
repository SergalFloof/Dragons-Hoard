package dragonshoard.forestry.apiculture.gui;

import dragonshoard.forestry.api.core.IErrorLogicSource;
import dragonshoard.forestry.core.owner.IOwnedTile;
import dragonshoard.forestry.core.tiles.IClimatised;
import dragonshoard.forestry.core.tiles.ITitled;

public interface IGuiBeeHousingDelegate extends ITitled, IErrorLogicSource, IOwnedTile, IClimatised {
	/**
	 * Returns scaled queen health or breeding progress
	 */
	int getHealthScaled(int i);

	String getHintKey();
}
