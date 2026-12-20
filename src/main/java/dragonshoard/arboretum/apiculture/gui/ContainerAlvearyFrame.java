package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.apiculture.inventory.InventoryAlvearyFrame;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyFrame;
import dragonshoard.arboretum.core.gui.ContainerTile;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class ContainerAlvearyFrame extends ContainerTile<TileAlvearyFrame> {

    public ContainerAlvearyFrame(
            MenuType<?> menuType,
            int containerId,
            Inventory playerInventory,
            TileAlvearyFrame tile) {

        super(menuType, containerId, tile);
        addPlayerInventory(playerInventory, 8, 62, 121);

        addSlot(new SlotFiltered(
                tile,
                InventoryAlvearyFrame.SLOT_FRAME,
                80,
                36
        ));
    }
}