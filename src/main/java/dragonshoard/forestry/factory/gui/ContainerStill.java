
package dragonshoard.forestry.factory.gui;

import net.minecraft.world.entity.player.Inventory;

import dragonshoard.forestry.registration.MenuRegistry;
import dragonshoard.forestry.core.gui.ContainerLiquidTanks;
import dragonshoard.forestry.core.gui.slots.SlotEmptyLiquidContainerIn;
import dragonshoard.forestry.core.gui.slots.SlotLiquidIn;
import dragonshoard.forestry.core.gui.slots.SlotOutput;
import dragonshoard.forestry.factory.inventory.InventoryStill;
import dragonshoard.forestry.factory.tiles.TileStill;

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
