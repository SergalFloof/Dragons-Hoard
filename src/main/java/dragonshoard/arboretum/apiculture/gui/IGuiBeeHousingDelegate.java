package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.api.core.IErrorLogicSource;
import dragonshoard.arboretum.core.owner.IOwnedTile;
import dragonshoard.arboretum.core.tiles.IClimatised;
import dragonshoard.arboretum.core.tiles.ITitled;

public interface IGuiBeeHousingDelegate extends ITitled, IErrorLogicSource, IOwnedTile, IClimatised {
	/**
	 * Returns scaled queen health or breeding progress
	 */
	int getHealthScaled(int i);

	String getHintKey();
}
