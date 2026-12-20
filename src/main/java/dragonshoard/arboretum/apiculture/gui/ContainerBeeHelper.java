
package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.apiculture.InventoryBeeHousing;
import dragonshoard.arboretum.apiculture.inventory.InventoryApiary;
import dragonshoard.arboretum.core.gui.ContainerForestry;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import dragonshoard.arboretum.core.gui.slots.SlotOutput;
import dragonshoard.arboretum.core.tiles.IFilterSlotDelegate;
import net.minecraft.world.Container;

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
