
package dragonshoard.arboretum.cultivation.gui;

import dragonshoard.arboretum.core.gui.ContainerLiquidTanks;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import dragonshoard.arboretum.core.gui.slots.SlotLiquidIn;
import dragonshoard.arboretum.core.gui.slots.SlotOutput;
import dragonshoard.arboretum.cultivation.inventory.InventoryPlanter;
import dragonshoard.arboretum.cultivation.tiles.TilePlanter;
import net.minecraft.world.entity.player.Player;

public class ContainerPlanter extends ContainerLiquidTanks<TilePlanter> {

    public ContainerPlanter(
            int containerId,
            Player player,
            TilePlanter tile) {

        super(
                null,
                containerId,
                tile,
                player.getInventory(),
                21,
                110
        );

        // Resources
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                addSlot(new SlotFiltered(
                        tile.getInternalInventory(),
                        InventoryPlanter.SLOT_RESOURCES_1 + j + i * 2,
                        11 + j * 18,
                        65 + i * 18
                ));
            }
        }

        // Germlings
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                addSlot(new SlotFiltered(
                        tile.getInternalInventory(),
                        InventoryPlanter.SLOT_GERMLINGS_1 + j + i * 2,
                        71 + j * 18,
                        65 + i * 18
                ));
            }
        }

        // Production
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                addSlot(new SlotOutput(
                        tile.getInternalInventory(),
                        InventoryPlanter.SLOT_PRODUCTION_1 + j + i * 2,
                        131 + j * 18,
                        65 + i * 18
                ));
            }
        }

        // Fertilizer
        addSlot(new SlotFiltered(
                tile.getInternalInventory(),
                InventoryPlanter.SLOT_FERTILIZER,
                83,
                22
        ));

        // Can Slot
        addSlot(new SlotLiquidIn(
                tile.getInternalInventory(),
                InventoryPlanter.SLOT_CAN,
                178,
                18
        ));
    }
}
