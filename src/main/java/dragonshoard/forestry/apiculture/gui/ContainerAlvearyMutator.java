package dragonshoard.forestry.apiculture.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

import dragonshoard.forestry.apiculture.inventory.InventoryAlvearyMutator;
import dragonshoard.forestry.apiculture.multiblock.TileAlvearyMutator;
import dragonshoard.forestry.core.gui.ContainerTile;
import dragonshoard.forestry.core.gui.slots.SlotFiltered;

public class ContainerAlvearyMutator extends ContainerTile<TileAlvearyMutator> {

    public ContainerAlvearyMutator(
            MenuType<?> menuType,
            int containerId,
            Inventory playerInventory,
            TileAlvearyMutator tile) {

        super(menuType, containerId, tile, playerInventory, 8, 87);

        addSlot(new SlotFiltered(
                tile,
                InventoryAlvearyMutator.SLOT_MUTATOR,
                79,
                30
        ));
    }
}