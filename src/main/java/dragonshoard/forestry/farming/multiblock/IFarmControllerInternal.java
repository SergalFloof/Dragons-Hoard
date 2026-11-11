package dragonshoard.forestry.farming.multiblock;

import dragonshoard.forestry.api.multiblock.IFarmController;
import dragonshoard.forestry.core.circuits.ISocketable;
import dragonshoard.forestry.core.fluids.ITankManager;
import dragonshoard.forestry.core.inventory.IInventoryAdapter;
import dragonshoard.forestry.core.multiblock.IMultiblockControllerInternal;
import dragonshoard.forestry.core.network.IStreamableGui;
import dragonshoard.forestry.core.owner.IOwnedTile;
import dragonshoard.forestry.core.tiles.IClimatised;
import dragonshoard.forestry.farming.gui.IFarmLedgerDelegate;

public interface IFarmControllerInternal extends IFarmController, IMultiblockControllerInternal, ISocketable, IClimatised, IOwnedTile, IStreamableGui {
	IFarmLedgerDelegate getFarmLedgerDelegate();

	IInventoryAdapter getInternalInventory();

	ITankManager getTankManager();
}
