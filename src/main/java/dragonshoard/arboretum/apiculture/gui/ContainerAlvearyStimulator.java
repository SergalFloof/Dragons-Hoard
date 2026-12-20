package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.apiculture.inventory.InventoryAlvearyStimulator;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyStimulator;
import dragonshoard.arboretum.core.gui.ContainerTile;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class ContainerAlvearyStimulator
        extends ContainerTile<TileAlvearyStimulator> {

    public ContainerAlvearyStimulator(
            MenuType<?> menuType,
            int containerId,
            Inventory playerInventory,
            TileAlvearyStimulator tile) {

        super(menuType, containerId, tile);
        addPlayerInventory(playerInventory, 8, 62, 121);

        addSlot(new SlotFiltered(
                tile,
                InventoryAlvearyStimulator.SLOT_CIRCUIT,
                44,
                37
        ));
    }
}