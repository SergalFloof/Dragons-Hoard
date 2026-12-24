package dragonshoard.core.block;

import javax.annotation.Nullable;

import dragonshoard.core.tile.TileBC_Neptune;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.BlockHitResult;

public abstract class BlockBCTile_Neptune
        extends BlockBCBase_Neptune
        implements EntityBlock {

    public BlockBCTile_Neptune(Properties properties, String id) {
        super(properties, id);
    }

    @Nullable
    public abstract TileBC_Neptune createTileEntity(
            Level level,
            BlockState state
    );

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return createTileEntity(
                null,
                state
        );
    }

    @Override
    public void onBlockExploded(
            BlockState state,
            Level level,
            BlockPos pos,
            Explosion explosion
    ) {
        BlockEntity tile = level.getBlockEntity(pos);

        if (tile instanceof TileBC_Neptune tileBC) {
            tileBC.onExplode(explosion);
        }

        super.onBlockExploded(state, level, pos, explosion);
    }

    @Override
    public void onRemove(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean isMoving
    ) {
        if (state.getBlock() != newState.getBlock()) {
            BlockEntity tile = level.getBlockEntity(pos);

            if (tile instanceof TileBC_Neptune tileBC) {
                tileBC.onRemove();
            }
        }

        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos pos,
            BlockState state,
            LivingEntity placer,
            ItemStack stack
    ) {
        BlockEntity tile = level.getBlockEntity(pos);

        if (tile instanceof TileBC_Neptune tileBC) {
            tileBC.onPlacedBy(placer, stack);
        }

        super.setPlacedBy(level, pos, state, placer, stack);
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        BlockEntity tile = level.getBlockEntity(pos);

        if (tile instanceof TileBC_Neptune tileBC) {
            boolean activated = tileBC.onActivated(
                    player,
                    hand,
                    hit.getDirection(),
                    (float) (hit.getLocation().x - pos.getX()),
                    (float) (hit.getLocation().y - pos.getY()),
                    (float) (hit.getLocation().z - pos.getZ())
            );

            return activated
                    ? InteractionResult.sidedSuccess(level.isClientSide)
                    : InteractionResult.PASS;
        }

        return super.use(state, level, pos, player, hand, hit);
    }

    @Override
    public void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block neighborBlock,
            BlockPos neighborPos,
            boolean isMoving
    ) {
        super.neighborChanged(
                state, level, pos, neighborBlock, neighborPos, isMoving
        );

        BlockEntity tile = level.getBlockEntity(pos);

        if (tile instanceof TileBC_Neptune tileBC) {
            tileBC.onNeighbourBlockChanged(neighborBlock, neighborPos);
        }
    }
}