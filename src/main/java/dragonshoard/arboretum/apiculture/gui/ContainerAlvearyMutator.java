package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.apiculture.inventory.InventoryAlvearyMutator;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyMutator;
import dragonshoard.arboretum.core.gui.ContainerTile;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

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