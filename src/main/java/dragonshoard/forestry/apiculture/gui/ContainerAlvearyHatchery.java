package dragonshoard.forestry.apiculture.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

import dragonshoard.forestry.apiculture.inventory.InventoryAlvearyHatchery;
import dragonshoard.forestry.apiculture.multiblock.TileAlvearyHatchery;
import dragonshoard.forestry.core.gui.ContainerTile;
import dragonshoard.forestry.core.gui.slots.SlotFiltered;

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
                    43 + i * 18,
                    35
            ));
        }
    }
}