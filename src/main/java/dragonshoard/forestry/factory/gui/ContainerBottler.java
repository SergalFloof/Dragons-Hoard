package dragonshoard.forestry.factory.gui;

import net.minecraft.world.entity.player.Inventory;

import dragonshoard.forestry.registration.MenuRegistry;
import dragonshoard.forestry.core.gui.ContainerLiquidTanks;
import dragonshoard.forestry.core.gui.slots.SlotEmptyLiquidContainerIn;
import dragonshoard.forestry.core.gui.slots.SlotLiquidIn;
import dragonshoard.forestry.core.gui.slots.SlotOutput;
import dragonshoard.forestry.factory.inventory.InventoryBottler;
import dragonshoard.forestry.factory.tiles.TileBottler;

public class ContainerBottler extends ContainerLiquidTanks<TileBottler> {

    public ContainerBottler(
            int containerId,
            Inventory playerInventory,
            TileBottler tile
    ) {
        super(MenuRegistry.BOTTLER.get(), containerId, tile, playerInventory, 8, 84);

        addSlot(new SlotLiquidIn(
                tile,
                InventoryBottler.SLOT_INPUT_FULL_CONTAINER,
                18, 7
        ));

        addSlot(new SlotOutput(
                tile,
                InventoryBottler.SLOT_EMPTYING_PROCESSING,
                18, 35
        ).setPickupWatcher(tile));

        addSlot(new SlotOutput(
                tile,
                InventoryBottler.SLOT_OUTPUT_EMPTY_CONTAINER,
                18, 63
        ));

        addSlot(new SlotEmptyLiquidContainerIn(
                tile,
                InventoryBottler.SLOT_INPUT_EMPTY_CONTAINER,
                142, 7
        ));

        addSlot(new SlotOutput(
                tile,
                InventoryBottler.SLOT_FILLING_PROCESSING,
                142, 35
        ).setPickupWatcher(tile));

        addSlot(new SlotOutput(
                tile,
                InventoryBottler.SLOT_OUTPUT_FULL_CONTAINER,
                142, 63
        ));
    }
}
