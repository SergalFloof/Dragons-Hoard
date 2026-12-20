package dragonshoard.arboretum.core.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class BlockMetadata extends Block implements IBlockMetadata, EntityBlock {

    public BlockMetadata(final Properties properties) {
        super(properties);
    }

    public static ItemStack getBlockDropped(
            IBlockMetadata block,
            BlockGetter world,
            BlockPos pos
    ) {
        TileEntityMetadata tile = TileEntityMetadata.getTile(world, pos);

        if (tile != null && !tile.hasDroppedBlock()) {
            int meta = block.getDroppedMeta(
                    world.getBlockState(pos),
                    tile.getTileMetadata()
            );

            return TileEntityMetadata.getItemStack((Block) block, meta);
        }

        return ItemStack.EMPTY;
    }

    public static void getDrops(
            NonNullList<ItemStack> drops,
            IBlockMetadata block,
            BlockGetter world,
            BlockPos pos
    ) {
        ItemStack drop = getBlockDropped(block, world, pos);

        if (!drop.isEmpty()) {
            drops.add(drop);
        }
    }

    public static boolean breakBlock(
            IBlockMetadata blockMetadata,
            @Nullable Player player,
            Level world,
            BlockPos pos
    ) {
        List<ItemStack> drops = new ArrayList<>();
        TileEntityMetadata tile = TileEntityMetadata.getTile(world, pos);

        if (tile != null && !tile.hasDroppedBlock()) {
            ItemStack drop = getBlockDropped(blockMetadata, world, pos);

            if (!drop.isEmpty()) {
                drops.add(drop);
            }
        }

        boolean hasBeenBroken = world.removeBlock(pos, false);

        if (hasBeenBroken
                && !world.isClientSide
                && !drops.isEmpty()
                && (player == null || !player.getAbilities().instabuild)) {

            for (ItemStack drop : drops) {
                Block.popResource(world, pos, drop);
            }

            if (tile != null) {
                tile.dropBlock();
            }
        }

        return hasBeenBroken;
    }

    public static ItemStack getPickBlock(BlockGetter world, BlockPos pos) {
        Block block = world.getBlockState(pos).getBlock();

        if (block instanceof IBlockMetadata metadata) {
            return getBlockDropped(metadata, world, pos);
        }

        return ItemStack.EMPTY;
    }

   

    @Override
    public void playerWillDestroy(
            Level world,
            BlockPos pos,
            BlockState state,
            Player player
    ) {
        super.playerWillDestroy(world, pos, state, player);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityMetadata(pos, state);
    }

    @Override
    public ItemStack getCloneItemStack(
            BlockState state,
            net.minecraft.world.phys.HitResult target,
            BlockGetter world,
            BlockPos pos,
            Player player
    ) {
        return getPickBlock(world, pos);
    }

    /*
     * IBLOCKMETADATA
     */

    @Override
    public String getDisplayName(final ItemStack itemStack) {
        return getName().getString();
    }

    @Override
    public int getPlacedMeta(
            final ItemStack item,
            final Level world,
            final BlockPos pos,
            final Direction clickedBlock
    ) {
        return TileEntityMetadata.getItemDamage(item);
    }

    @Override
    public int getDroppedMeta(BlockState state, int tileMetadata) {
        return getMetaFromState(state);
    }

    /**
     * Replaces the old Block#getMetaFromState method.
     * Metadata-aware subclasses can override this method.
     */
    public int getMetaFromState(BlockState state) {
        return 0;
    }
}