
package dragonshoard.binnie.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class BlockMetadata extends Block implements IBlockMetadata {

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
        Block block = (Block) blockMetadata;

        TileEntityMetadata tile = TileEntityMetadata.getTile(world, pos);

        if (tile != null && !tile.hasDroppedBlock()) {
        	block.getDrops(
        		    world.getBlockState(pos),
        		    new LootContext.Builder((ServerLevel) world)
        		        .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
        		        .withOptionalParameter(LootContextParams.BLOCK_ENTITY, tile)
        		);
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

    public static ItemStack getPickBlock(Level world, BlockPos pos) {
        Block block = world.getBlockState(pos).getBlock();
        return getBlockDropped((IBlockMetadata) block, world, pos);
    }

    @Override
    public void getDrops(
            BlockState state,
            net.minecraft.world.level.storage.loot.LootContext.Builder builder
    ) {
        // Metadata-specific drops are handled by the block's loot/drop integration.
    }

    @Override
    public BlockState playerWillDestroy(
            Level world,
            BlockPos pos,
            BlockState state,
            Player player
    ) {
        if (!world.isClientSide && !player.getAbilities().instabuild) {
            List<ItemStack> drops = new ArrayList<>();
            getDrops(
                    NonNullList.create(),
                    this,
                    world,
                    pos
            );

            TileEntityMetadata tile = TileEntityMetadata.getTile(world, pos);

            if (tile != null && !tile.hasDroppedBlock()) {
                ItemStack drop = getBlockDropped(this, world, pos);

                if (!drop.isEmpty()) {
                    drops.add(drop);
                }
            }

            for (ItemStack drop : drops) {
                Block.popResource(world, pos, drop);
            }

            if (tile != null) {
                tile.dropBlock();
            }
        }

        return super.playerWillDestroy(world, pos, state, player);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityMetadata(pos, state);
    }

    @Override
    public boolean hasBlockEntity(BlockState state) {
        return true;
    }

    @Override
    public ItemStack getCloneItemStack(
            BlockState state,
            BlockHitResult target,
            BlockGetter world,
            BlockPos pos,
            Player player
    ) {
        return getPickBlock((Level) world, pos);
    }

    /* IBLOCKMETADATA */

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
}
