
package dragonshoard.forestry.apiculture.gui;

import net.minecraft.world.Container;

import dragonshoard.forestry.apiculture.InventoryBeeHousing;
import dragonshoard.forestry.apiculture.inventory.InventoryApiary;
import dragonshoard.forestry.core.gui.ContainerForestry;
import dragonshoard.forestry.core.gui.slots.SlotFiltered;
import dragonshoard.forestry.core.gui.slots.SlotOutput;
import dragonshoard.forestry.core.tiles.IFilterSlotDelegate;

public abstract class ContainerBeeHelper {

    public static <T extends Container & IFilterSlotDelegate> void addSlots(
            ContainerForestry container,
            T inventory,
            boolean hasFrames
    ) {
        // Queen / Princess
        container.addForestrySlot(
                new SlotFiltered(inventory, InventoryBeeHousing.SLOT_QUEEN, 29, 39)
        );

        // Drone
        container.addForestrySlot(
                new SlotFiltered(inventory, InventoryBeeHousing.SLOT_DRONE, 29, 65)
        );

        // Frames
        if (hasFrames) {
            int slotFrames = InventoryApiary.SLOT_FRAMES_1;

            container.addForestrySlot(
                    new SlotFiltered(inventory, slotFrames++, 66, 23)
            );
            container.addForestrySlot(
                    new SlotFiltered(inventory, slotFrames++, 66, 52)
            );
            container.addForestrySlot(
                    new SlotFiltered(inventory, slotFrames, 66, 81)
            );
        }

        // Product inventory
        int slotProduct = InventoryBeeHousing.SLOT_PRODUCT_1;

        container.addForestrySlot(
                new SlotOutput(inventory, slotProduct++, 116, 52)
        );
        container.addForestrySlot(
                new SlotOutput(inventory, slotProduct++, 137, 39)
        );
        container.addForestrySlot(
                new SlotOutput(inventory, slotProduct++, 137, 65)
        );
        container.addForestrySlot(
                new SlotOutput(inventory, slotProduct++, 116, 78)
        );
        container.addForestrySlot(
                new SlotOutput(inventory, slotProduct++, 95, 65)
        );
        container.addForestrySlot(
                new SlotOutput(inventory, slotProduct++, 95, 39)
        );
        container.addForestrySlot(
                new SlotOutput(inventory, slotProduct, 116, 26)
        );
    }
}
