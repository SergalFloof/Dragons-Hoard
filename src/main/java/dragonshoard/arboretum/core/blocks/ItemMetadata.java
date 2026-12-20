package dragonshoard.arboretum.core.blocks;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ItemMetadata extends BlockItem {

    public ItemMetadata(final Block block) {
        super(block, new Item.Properties());
    }

    @Override
    protected boolean placeBlock(
            final BlockPlaceContext context,
            final BlockState newState
    ) {
        if (!(this.getBlock() instanceof IBlockMetadata metadataBlock)) {
            return false;
        }

        final ItemStack stack = context.getItemInHand();

        final int placedMeta = metadataBlock.getPlacedMeta(
                stack,
                context.getLevel(),
                context.getClickedPos(),
                context.getClickedFace()
        );

        if (placedMeta < 0) {
            return false;
        }

        if (!context.getLevel().setBlock(context.getClickedPos(), newState, 3)) {
            return false;
        }

        final TileEntityMetadata tile = TileEntityMetadata.getTile(
                context.getLevel(),
                context.getClickedPos()
        );

        if (tile != null) {
            tile.setTileMetadata(placedMeta, false);
        }

        return true;
    }

    @Override
    public Component getName(final ItemStack stack) {
        if (this.getBlock() instanceof IBlockMetadata metadataBlock) {
            return Component.literal(metadataBlock.getDisplayName(stack));
        }

        return super.getName(stack);
    }
}