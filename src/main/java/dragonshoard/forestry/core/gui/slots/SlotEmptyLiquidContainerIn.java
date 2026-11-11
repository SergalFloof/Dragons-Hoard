
package dragonshoard.forestry.core.gui.slots;

import net.minecraft.world.Container;

import dragonshoard.forestry.core.tiles.IFilterSlotDelegate;

public class SlotEmptyLiquidContainerIn extends SlotFiltered {

    public <T extends Container & IFilterSlotDelegate> SlotEmptyLiquidContainerIn(
            T inventory,
            int slotIndex,
            int xPos,
            int yPos
    ) {
        super(inventory, slotIndex, xPos, yPos);
    }
}
