
package dragonshoard.arboretum.apiculture.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import dragonshoard.arboretum.apiculture.inventory.InventoryAlvearySieve;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearySieve;
import dragonshoard.arboretum.core.gui.ContainerTile;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import dragonshoard.arboretum.core.gui.slots.SlotOutput;
import dragonshoard.core.inventory.watchers.ISlotPickupWatcher;

public class ContainerAlvearySieve extends ContainerTile<TileAlvearySieve> {

	public ContainerAlvearySieve(
	        MenuType<?> menuType,
	        int containerId,
	        Inventory playerInventory,
	        TileAlvearySieve tile) {
	    super(menuType, containerId, tile, playerInventory, 8, 87);

	    ISlotPickupWatcher crafter = tile.getCrafter();

	    addSlot(new SlotOutput(tile, 0, 94, 52).setPickupWatcher(crafter));
	    addSlot(new SlotOutput(tile, 1, 115, 39).setPickupWatcher(crafter));
	    addSlot(new SlotOutput(tile, 2, 73, 39).setPickupWatcher(crafter));
	    addSlot(new SlotOutput(tile, 3, 94, 26).setPickupWatcher(crafter));
	    addSlot(new SlotFiltered(
	            tile, InventoryAlvearySieve.SLOT_SIEVE, 43, 39
	    ).setPickupWatcher(crafter));
	}
}
