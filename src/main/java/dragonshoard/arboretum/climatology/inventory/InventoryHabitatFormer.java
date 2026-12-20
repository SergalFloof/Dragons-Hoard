package dragonshoard.arboretum.climatology.inventory;

import dragonshoard.arboretum.climatology.tiles.TileHabitatFormer;
import dragonshoard.arboretum.core.inventory.InventoryAdapterTile;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidUtil;

public class InventoryHabitatFormer extends InventoryAdapterTile<TileHabitatFormer> {

    public static final short SLOT_INPUT = 0;

    public InventoryHabitatFormer(TileHabitatFormer tile) {
        super(tile, 1, "Items");
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        if (slotIndex == SLOT_INPUT) {
            return FluidUtil.getFluidContained(itemStack)
                    .filter(tile.getTankManager()::canFillFluidType)
                    .isPresent();
        }

        return false;
    }
}