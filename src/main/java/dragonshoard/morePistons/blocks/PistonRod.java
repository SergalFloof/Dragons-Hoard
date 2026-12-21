
package com.jiraiyah.morePistons.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PistonRod extends Block {

    public static final DirectionProperty FACING = DirectionProperty.create("facing");

    // Directional bounds ported from the original 1.7.10 rod.
    // The rod extends from the base side of its cell toward the piston head.
    private static final VoxelShape ROD_DOWN =
            Block.box(6.0, 4.0, 6.0, 10.0, 20.0, 10.0);
    private static final VoxelShape ROD_UP =
            Block.box(6.0, -4.0, 6.0, 10.0, 12.0, 10.0);
    private static final VoxelShape ROD_NORTH =
            Block.box(6.0, 6.0, 4.0, 10.0, 10.0, 20.0);
    private static final VoxelShape ROD_SOUTH =
            Block.box(6.0, 6.0, -4.0, 10.0, 10.0, 12.0);
    private static final VoxelShape ROD_WEST =
            Block.box(4.0, 6.0, 6.0, 20.0, 10.0, 10.0);
    private static final VoxelShape ROD_EAST =
            Block.box(-4.0, 6.0, 6.0, 12.0, 10.0, 10.0);

    // Collision bounds retain the slightly wider horizontal contact areas
    // used by the original rod block.
    private static final VoxelShape COLLISION_NORTH =
            Block.box(4.0, 4.0, 4.0, 12.0, 10.0, 20.0);
    private static final VoxelShape COLLISION_SOUTH =
            Block.box(4.0, 6.0, 4.0, 12.0, 10.0, 12.0);
    private static final VoxelShape COLLISION_WEST =
            Block.box(4.0, 4.0, 4.0, 20.0, 12.0, 12.0);
    private static final VoxelShape COLLISION_EAST =
            Block.box(-4.0, 6.0, 4.0, 12.0, 10.0, 12.0);

    public PistonRod(String name) {
        super(Properties.of()
                .strength(0.3F)
                .noLootTable());

        registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(
                FACING, context.getClickedFace());
    }

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {

        return switch (state.getValue(FACING)) {
            case DOWN -> ROD_DOWN;
            case UP -> ROD_UP;
            case NORTH -> ROD_NORTH;
            case SOUTH -> ROD_SOUTH;
            case WEST -> ROD_WEST;
            case EAST -> ROD_EAST;
        };
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {

        return switch (state.getValue(FACING)) {
            case DOWN -> ROD_DOWN;
            case UP -> ROD_UP;
            case NORTH -> COLLISION_NORTH;
            case SOUTH -> COLLISION_SOUTH;
            case WEST -> COLLISION_WEST;
            case EAST -> COLLISION_EAST;
        };
    }

    @Override
    public boolean propagatesSkylightDown(
            BlockState state,
            BlockGetter level,
            BlockPos pos) {
        return true;
    }

    @Override
    public VoxelShape getOcclusionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos) {
        return Shapes.empty();
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public void playerWillDestroy(
            Level level,
            BlockPos pos,
            BlockState state,
            net.minecraft.world.entity.player.Player player) {

        super.playerWillDestroy(level, pos, state, player);

        if (level.isClientSide) {
            return;
        }

        Direction facing = state.getValue(FACING);
        removeConnectedChain(level, pos, facing);
        removeConnectedChain(level, pos, facing.getOpposite());
    }

    /**
     * Breaking one rod removes the connected rods and terminal extension
     * in that direction, matching the original mod's chain cleanup.
     */
    private void removeConnectedChain(
            Level level,
            BlockPos start,
            Direction direction) {

        BlockPos cursor = start.relative(direction);

        while (true) {
            BlockState connected = level.getBlockState(cursor);

            if (!(connected.getBlock() instanceof PistonRod)
                    && !(connected.getBlock() instanceof PistonExtension)) {
                return;
            }

            boolean anotherRod = connected.getBlock() instanceof PistonRod;
            level.removeBlock(cursor, false);

            if (!anotherRod) {
                return;
            }

            cursor = cursor.relative(direction);
        }
    }
}