
package dragonshoard.arboretum.factory.gui;

import dragonshoard.arboretum.core.gui.ContainerLiquidTanksSocketed;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import dragonshoard.arboretum.core.gui.slots.SlotLiquidIn;
import dragonshoard.arboretum.core.gui.slots.SlotOutput;
import dragonshoard.arboretum.factory.inventory.InventorySqueezer;
import dragonshoard.arboretum.factory.tiles.TileSqueezer;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.world.entity.player.Inventory;

public class ContainerSqueezer extends ContainerLiquidTanksSocketed<TileSqueezer> {

    public ContainerSqueezer(
            int containerId,
            Inventory playerInventory,
            TileSqueezer tile
    ) {
        super(
                MenuRegistry.SQUEEZER.get(),
                containerId,
                tile,
                playerInventory.player,
                8,
                84
        );

        // Resource inventory
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                addSlot(new SlotFiltered(
                        tile,
                        column + row * 3,
                        17 + column * 18,
                        21 + row * 18
                ));
            }
        }

        // Remnants slot
        addSlot(new SlotOutput(
                tile,
                InventorySqueezer.SLOT_REMNANT,
                97,
                60
        ));

        // Can input slot
        addSlot(new SlotLiquidIn(
                tile,
                InventorySqueezer.SLOT_CAN_INPUT,
                147,
                24
        ));

        // Can output slot
        addSlot(new SlotOutput(
                tile,
                InventorySqueezer.SLOT_CAN_OUTPUT,
                147,
                60
        ));
    }
}
