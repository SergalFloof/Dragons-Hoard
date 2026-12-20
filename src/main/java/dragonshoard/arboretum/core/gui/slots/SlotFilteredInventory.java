
package dragonshoard.arboretum.core.gui.slots;

import dragonshoard.arboretum.core.tiles.IFilterSlotDelegate;
import net.minecraft.world.Container;

/**
 * Useful for inventory sorting integrations.
 * Works like SlotFiltered but allows sorting integrations to recognize it.
 */
public class SlotFilteredInventory extends SlotFiltered {

    public <T extends Container & IFilterSlotDelegate> SlotFilteredInventory(
            T inventory,
            int slotIndex,
            int xPos,
            int yPos
    ) {
        super(inventory, slotIndex, xPos, yPos);
    }
}
