package dragonshoard.forestry.botany.items;


import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.core.blocks.ItemMetadata;
import dragonshoard.forestry.core.blocks.TileEntityMetadata;
import dragonshoard.forestry.core.items.IColoredItem;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class ItemStainedGlass extends ItemMetadata implements IColoredItem {

    public ItemStainedGlass(Block block) {
        super(block);
    }

    @Override
    public int getColorFromItemstack(ItemStack stack, int tintIndex) {
        EnumFlowerColor color = EnumFlowerColor.get(
            TileEntityMetadata.getItemDamage(stack)
        );

        return color.getFlowerColorAllele().getColor(false);
    }
}