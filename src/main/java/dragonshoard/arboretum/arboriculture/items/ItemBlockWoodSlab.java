
package dragonshoard.arboretum.arboriculture.items;

import dragonshoard.arboretum.arboriculture.blocks.BlockForestrySlab;
import net.minecraft.world.item.ItemStack;

public class ItemBlockWoodSlab extends ItemBlockWood<BlockForestrySlab<?>> {

    public ItemBlockWoodSlab(
            BlockForestrySlab<?> block,
            BlockForestrySlab<?> slab,
            BlockForestrySlab<?> doubleSlab) {

        super(block);
    }

    @Override
    public int getBurnTime(ItemStack stack) {
        return getBlock().isFireproof() ? 0 : 150;
    }
}
