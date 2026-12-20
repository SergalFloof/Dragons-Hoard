
package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.apiculture.multiblock.TileAlvearySwarmer;
import dragonshoard.arboretum.core.gui.ContainerTile;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class ContainerAlvearySwarmer extends ContainerTile<TileAlvearySwarmer> {

    public ContainerAlvearySwarmer(
            MenuType<?> menuType,
            int containerId,
            Inventory playerInventory,
            TileAlvearySwarmer tile
    ) {
        super(menuType, containerId, tile, playerInventory, 8, 87);

        addForestrySlot(new SlotFiltered(tile, 0, 79, 52));
        addForestrySlot(new SlotFiltered(tile, 1, 100, 39));
        addForestrySlot(new SlotFiltered(tile, 2, 58, 39));
        addForestrySlot(new SlotFiltered(tile, 3, 79, 26));
    }
}
