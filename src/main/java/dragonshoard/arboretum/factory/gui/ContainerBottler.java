package dragonshoard.arboretum.factory.gui;

import dragonshoard.arboretum.core.gui.ContainerLiquidTanks;
import dragonshoard.arboretum.core.gui.slots.SlotEmptyLiquidContainerIn;
import dragonshoard.arboretum.core.gui.slots.SlotLiquidIn;
import dragonshoard.arboretum.core.gui.slots.SlotOutput;
import dragonshoard.arboretum.factory.inventory.InventoryBottler;
import dragonshoard.arboretum.factory.tiles.TileBottler;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.world.entity.player.Inventory;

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
