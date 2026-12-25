package dragonshoard.arboretum.design.items;

import dragonshoard.arboretum.core.blocks.ItemMetadata;
import dragonshoard.arboretum.core.blocks.TileEntityMetadata;
import dragonshoard.arboretum.core.items.IColoredItem;
import dragonshoard.arboretum.design.DesignHelper;
import dragonshoard.arboretum.design.blocks.BlockDesign;
import dragonshoard.arboretum.design.blocks.DesignBlock;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemDesign extends ItemMetadata implements IColoredItem {

    public ItemDesign(final BlockDesign block) {
        super(block);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public int getColorFromItemstack(
            final ItemStack stack,
            final int tintIndex
    ) {
        final BlockDesign block = (BlockDesign) this.getBlock();

        final int metadata = TileEntityMetadata.getItemDamage(stack);
        final DesignBlock designBlock = DesignHelper.getDesignBlock(
                block.getDesignSystem(),
                metadata
        );

        final int color = tintIndex > 0
                ? designBlock.getSecondaryColour()
                : designBlock.getPrimaryColour();


        return color;
    }
}