package dragonshoard.forestry.core.gui.slots;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.InventoryMenu;

import dragonshoard.forestry.core.tiles.IFilterSlotDelegate;

public class SlotLiquidIn extends SlotFiltered {

    public <T extends Container & IFilterSlotDelegate> SlotLiquidIn(
            T inventory,
            int slotIndex,
            int xPos,
            int yPos
    ) {
        super(inventory, slotIndex, xPos, yPos);
        setBackground(
                InventoryMenu.BLOCK_ATLAS,
                new ResourceLocation("forestry", "gui/slots/liquid")
        );
    }
}
