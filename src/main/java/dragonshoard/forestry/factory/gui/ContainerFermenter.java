
package dragonshoard.forestry.factory.gui;

import net.minecraft.world.entity.player.Inventory;
import dragonshoard.forestry.registration.MenuRegistry;
import dragonshoard.forestry.core.gui.ContainerLiquidTanks;
import dragonshoard.forestry.core.gui.slots.SlotEmptyLiquidContainerIn;
import dragonshoard.forestry.core.gui.slots.SlotFiltered;
import dragonshoard.forestry.core.gui.slots.SlotLiquidIn;
import dragonshoard.forestry.core.gui.slots.SlotOutput;
import dragonshoard.forestry.factory.inventory.InventoryFermenter;
import dragonshoard.forestry.factory.tiles.TileFermenter;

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
