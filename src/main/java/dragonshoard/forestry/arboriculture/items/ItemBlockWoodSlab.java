
package dragonshoard.forestry.arboriculture.items;

import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.arboriculture.blocks.BlockForestrySlab;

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
