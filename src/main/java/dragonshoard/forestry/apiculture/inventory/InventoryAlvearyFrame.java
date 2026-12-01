
package dragonshoard.forestry.apiculture.inventory;

import dragonshoard.forestry.api.apiculture.IHiveFrame;
import dragonshoard.forestry.apiculture.multiblock.TileAlvearyFrame;
import dragonshoard.forestry.core.inventory.InventoryAdapterTile;

import net.minecraft.world.item.ItemStack;

public class InventoryAlvearyFrame
        extends InventoryAdapterTile<TileAlvearyFrame> {

    public static final int SLOT_FRAME = 0;

    public InventoryAlvearyFrame(TileAlvearyFrame alvearyFrame) {
        super(alvearyFrame, 1, "Frame");
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        return slotIndex == SLOT_FRAME
                && !itemStack.isEmpty()
                && itemStack.getItem() instanceof IHiveFrame;
    }
}
