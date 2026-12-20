package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.apiculture.inventory.InventoryAlvearyHatchery;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyHatchery;
import dragonshoard.arboretum.core.gui.ContainerTile;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class ContainerAlvearyHatchery
        extends ContainerTile<TileAlvearyHatchery> {

    public ContainerAlvearyHatchery(
            MenuType<?> menuType,
            int containerId,
            Inventory playerInventory,
            TileAlvearyHatchery tile) {

        super(menuType, containerId, tile);
        addPlayerInventory(playerInventory, 8, 62, 121);

        for (int i = 0; i < InventoryAlvearyHatchery.SLOT_LARVAE.length; i++) {
            addSlot(new SlotFiltered(
                    tile,
                    InventoryAlvearyHatchery.SLOT_LARVAE[i],
                    44 + i * 18,
                    37
            ));
        }
    }
}