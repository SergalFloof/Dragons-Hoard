
package dragonshoard.arboretum.factory.gui;

import dragonshoard.arboretum.core.gui.ContainerLiquidTanks;
import dragonshoard.arboretum.core.gui.slots.SlotEmptyLiquidContainerIn;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import dragonshoard.arboretum.core.gui.slots.SlotLiquidIn;
import dragonshoard.arboretum.core.gui.slots.SlotOutput;
import dragonshoard.arboretum.factory.inventory.InventoryFermenter;
import dragonshoard.arboretum.factory.tiles.TileFermenter;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.world.entity.player.Inventory;

public class ContainerFermenter extends ContainerLiquidTanks<TileFermenter> {

    public ContainerFermenter(
            int containerId,
            Inventory playerInventory,
            TileFermenter fermenter
    ) {
        super(MenuRegistry.FERMENTER.get(), containerId, fermenter, playerInventory, 8, 84);

        addSlot(new SlotFiltered(
                fermenter,
                InventoryFermenter.SLOT_RESOURCE,
                85,
                23
        ));

        addSlot(new SlotFiltered(
                fermenter,
                InventoryFermenter.SLOT_FUEL,
                75,
                57
        ));

        addSlot(new SlotOutput(
                fermenter,
                InventoryFermenter.SLOT_CAN_OUTPUT,
                150,
                58
        ));

        addSlot(new SlotEmptyLiquidContainerIn(
                fermenter,
                InventoryFermenter.SLOT_CAN_INPUT,
                150,
                22
        ));

        addSlot(new SlotLiquidIn(
                fermenter,
                InventoryFermenter.SLOT_INPUT,
                10,
                40
        ));

        addDataSlot(fermenter.fuelBurnTimeData);
        addDataSlot(fermenter.fuelTotalTimeData);
        addDataSlot(fermenter.fermentationTimeData);
        addDataSlot(fermenter.fermentationTotalTimeData);
    }
}
