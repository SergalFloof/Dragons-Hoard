
package dragonshoard.arboretum.factory.gui;

import dragonshoard.arboretum.core.gui.ContainerLiquidTanks;
import dragonshoard.arboretum.core.gui.slots.SlotEmptyLiquidContainerIn;
import dragonshoard.arboretum.core.gui.slots.SlotLiquidIn;
import dragonshoard.arboretum.core.gui.slots.SlotOutput;
import dragonshoard.arboretum.factory.inventory.InventoryStill;
import dragonshoard.arboretum.factory.tiles.TileStill;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.world.entity.player.Inventory;

public class ContainerStill extends ContainerLiquidTanks<TileStill> {

    public ContainerStill(
            int containerId,
            Inventory playerInventory,
            TileStill tile
    ) {
        super(MenuRegistry.STILL.get(), containerId, tile, playerInventory, 8, 84);

        addSlot(new SlotOutput(
                tile,
                InventoryStill.SLOT_PRODUCT,
                150,
                54
        ));

        addSlot(new SlotEmptyLiquidContainerIn(
                tile,
                InventoryStill.SLOT_RESOURCE,
                150,
                18
        ));

        addSlot(new SlotLiquidIn(
                tile,
                InventoryStill.SLOT_CAN,
                10,
                36
        ));
    }
}
