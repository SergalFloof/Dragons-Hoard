
package dragonshoard.misc.pipes.block;

import dragonshoard.misc.pipes.tile.TilePipeHolder;
import dragonshoard.registry.BlockEntityReg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockPipeHolder extends BaseEntityBlock {

    private static final VoxelShape CENTER =
            box(4, 4, 4, 12, 12, 12);

    private static final VoxelShape DOWN =
            box(4, 0, 4, 12, 4, 12);
    private static final VoxelShape UP =
            box(4, 12, 4, 12, 16, 12);
    private static final VoxelShape NORTH =
            box(4, 4, 0, 12, 12, 4);
    private static final VoxelShape SOUTH =
            box(4, 4, 12, 12, 12, 16);
    private static final VoxelShape WEST =
            box(0, 4, 4, 4, 12, 12);
    private static final VoxelShape EAST =
            box(12, 4, 4, 16, 12, 12);

    private static final VoxelShape[] CONNECTIONS = {
            DOWN, UP, NORTH, SOUTH, WEST, EAST
    };

    public BlockPipeHolder(Properties properties) {
        super(properties
                .strength(0.25F, 3.0F)
                .noOcclusion()
                .isValidSpawn((state, level, pos, entityType) -> false));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return BlockEntityReg.PIPE_HOLDER.get().create(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return getPipeShape(level, pos);
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return getPipeShape(level, pos);
    }

    private VoxelShape getPipeShape(BlockGetter level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (!(blockEntity instanceof TilePipeHolder pipeHolder)) {
            return CENTER;
        }

        if (pipeHolder.getPipe() == null) {
            return CENTER;
        }

        VoxelShape result = CENTER;

        for (Direction direction : Direction.values()) {
        	if (pipeHolder.getPipe().isConnected(direction)) {
                result = Shapes.or(
                        result,
                        CONNECTIONS[direction.ordinal()]
                );
            }
        }

        return result;
    }

    @Override
    public VoxelShape getVisualShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return getShape(state, level, pos, context);
    }

    @Override
    public boolean propagatesSkylightDown(
            BlockState state,
            BlockGetter level,
            BlockPos pos
    ) {
        return true;
    }

    @Override
    public float getShadeBrightness(
            BlockState state,
            BlockGetter level,
            BlockPos pos
    ) {
        return 1.0F;
    }

    @Override
    public boolean skipRendering(
            BlockState state,
            BlockState adjacentState,
            Direction direction
    ) {
        return adjacentState.is(this);
    }

    @Override
    public void entityInside(
            BlockState state,
            Level level,
            BlockPos pos,
            Entity entity
    ) {
        super.entityInside(state, level, pos, entity);
    }

    @Override
    public void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block block,
            BlockPos fromPos,
            boolean moving
    ) {
        super.neighborChanged(
                state,
                level,
                pos,
                block,
                fromPos,
                moving
        );

        if (level.isClientSide) {
            return;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity instanceof TilePipeHolder pipeHolder
                && pipeHolder.getPipe() != null) {
            pipeHolder.getPipe().markForUpdate();
        }
    }

    @Override
    public void onRemove(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean moving
    ) {
        if (!state.is(newState.getBlock())) {
            BlockEntity blockEntity = level.getBlockEntity(pos);

            super.onRemove(state, level, pos, newState, moving);
        }
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {
        if (level.isClientSide) {
            return createTickerHelper(
                    type,
                    BlockEntityReg.PIPE_HOLDER.get(),
                    TilePipeHolder::clientTick
            );
        }

        return createTickerHelper(
                type,
                BlockEntityReg.PIPE_HOLDER.get(),
                TilePipeHolder::serverTick
        );
    }
}
