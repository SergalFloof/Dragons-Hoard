package dragonshoard.forestry.design.items;

import dragonshoard.forestry.core.blocks.ItemMetadata;
import dragonshoard.forestry.core.blocks.TileEntityMetadata;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.design.DesignHelper;
import dragonshoard.forestry.design.blocks.BlockDesign;
import dragonshoard.forestry.design.blocks.DesignBlock;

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

        final DesignBlock designBlock = DesignHelper.getDesignBlock(
                block.getDesignSystem(),
                TileEntityMetadata.getItemDamage(stack)
        );

        if (tintIndex > 0) {
            return designBlock.getSecondaryColour();
        }

        return designBlock.getPrimaryColour();
    }
}