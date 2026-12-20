package dragonshoard.arboretum.sorting.gui;

import dragonshoard.arboretum.core.config.Constants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SlotFilterFacing extends Slot {

    private static final ResourceLocation BEE_SLOT_TEXTURE =
    		new ResourceLocation(Constants.ASSETS, "gui/slots/bee");

    public SlotFilterFacing(
            Container inventory,
            int index,
            int xPosition,
            int yPosition
    ) {
        super(inventory, index, xPosition, yPosition);

        setBackground(InventoryMenu.BLOCK_ATLAS, BEE_SLOT_TEXTURE);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }
}