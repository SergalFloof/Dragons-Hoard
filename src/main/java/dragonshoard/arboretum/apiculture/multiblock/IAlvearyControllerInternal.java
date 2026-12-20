package dragonshoard.arboretum.apiculture.multiblock;

import dragonshoard.arboretum.api.climate.IClimateListener;
import dragonshoard.arboretum.api.multiblock.IAlvearyController;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.arboretum.core.multiblock.IMultiblockControllerInternal;
import dragonshoard.arboretum.core.network.IStreamableGui;
import dragonshoard.arboretum.core.owner.IOwnedTile;
import dragonshoard.arboretum.core.tiles.IClimatised;

public interface IAlvearyControllerInternal extends IAlvearyController, IMultiblockControllerInternal, IClimatised, IOwnedTile, IStreamableGui {
	IInventoryAdapter getInternalInventory();

	IClimateListener getClimateListener();

	int getHealthScaled(int i);
}
