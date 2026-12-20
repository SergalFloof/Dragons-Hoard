package dragonshoard.arboretum.farming.multiblock;

import dragonshoard.arboretum.api.multiblock.IFarmController;
import dragonshoard.arboretum.core.circuits.ISocketable;
import dragonshoard.arboretum.core.fluids.ITankManager;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.arboretum.core.multiblock.IMultiblockControllerInternal;
import dragonshoard.arboretum.core.network.IStreamableGui;
import dragonshoard.arboretum.core.owner.IOwnedTile;
import dragonshoard.arboretum.core.tiles.IClimatised;
import dragonshoard.arboretum.farming.gui.IFarmLedgerDelegate;

public interface IFarmControllerInternal extends IFarmController, IMultiblockControllerInternal, ISocketable, IClimatised, IOwnedTile, IStreamableGui {
	IFarmLedgerDelegate getFarmLedgerDelegate();

	IInventoryAdapter getInternalInventory();

	ITankManager getTankManager();
}
