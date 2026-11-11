package dragonshoard.forestry.apiculture.multiblock;

import dragonshoard.forestry.api.climate.IClimateListener;
import dragonshoard.forestry.api.multiblock.IAlvearyController;
import dragonshoard.forestry.core.inventory.IInventoryAdapter;
import dragonshoard.forestry.core.multiblock.IMultiblockControllerInternal;
import dragonshoard.forestry.core.network.IStreamableGui;
import dragonshoard.forestry.core.owner.IOwnedTile;
import dragonshoard.forestry.core.tiles.IClimatised;

public interface IAlvearyControllerInternal extends IAlvearyController, IMultiblockControllerInternal, IClimatised, IOwnedTile, IStreamableGui {
	IInventoryAdapter getInternalInventory();

	IClimateListener getClimateListener();

	int getHealthScaled(int i);
}
