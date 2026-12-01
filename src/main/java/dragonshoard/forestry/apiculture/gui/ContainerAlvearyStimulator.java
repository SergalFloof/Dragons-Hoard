package dragonshoard.forestry.apiculture.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

import dragonshoard.forestry.apiculture.inventory.InventoryAlvearyStimulator;
import dragonshoard.forestry.apiculture.multiblock.TileAlvearyStimulator;
import dragonshoard.forestry.core.gui.ContainerTile;
import dragonshoard.forestry.core.gui.slots.SlotFiltered;

public class ContainerAlvearyStimulator
        extends ContainerTile<TileAlvearyStimulator> {

    public ContainerAlvearyStimulator(
            MenuType<?> menuType,
            int containerId,
            Inventory playerInventory,
            TileAlvearyStimulator tile) {

        super(menuType, containerId, tile, playerInventory, 8, 87);

        addSlot(new SlotFiltered(
                tile,
                InventoryAlvearyStimulator.SLOT_CIRCUIT,
                41,
                28
        ));
    }
}