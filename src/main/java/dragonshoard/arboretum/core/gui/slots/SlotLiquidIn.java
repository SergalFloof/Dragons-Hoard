package dragonshoard.arboretum.core.gui.slots;

import dragonshoard.arboretum.core.tiles.IFilterSlotDelegate;
import dragonshoard.arboretum.core.config.Constants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.InventoryMenu;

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
                new ResourceLocation(Constants.ASSETS, "gui/slots/liquid")
        );
    }
}
