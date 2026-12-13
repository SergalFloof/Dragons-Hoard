package dragonshoard.forestry.apiculture.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

import dragonshoard.forestry.apiculture.inventory.InventoryAlvearyFrame;
import dragonshoard.forestry.apiculture.multiblock.TileAlvearyFrame;
import dragonshoard.forestry.core.gui.ContainerTile;
import dragonshoard.forestry.core.gui.slots.SlotFiltered;

public class ContainerAlvearyFrame extends ContainerTile<TileAlvearyFrame> {

    public ContainerAlvearyFrame(
            MenuType<?> menuType,
            int containerId,
            Inventory playerInventory,
            TileAlvearyFrame tile) {

        super(menuType, containerId, tile);
        addPlayerInventory(playerInventory, 8, 62, 142);

        addSlot(new SlotFiltered(
                tile,
                InventoryAlvearyFrame.SLOT_FRAME,
                79,
                30
        ));
    }
}