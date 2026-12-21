package com.jiraiyah.morePistons.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PistonExtension extends Block {
    public static final DirectionProperty FACING = DirectionProperty.create("facing");
    public static final BooleanProperty STICKY = BooleanProperty.create("sticky");
    public static final BooleanProperty SHORT = BooleanProperty.create("short");

    public PistonExtension(String name) {
        super(Properties.of().strength(0.5F).sound(SoundType.WOOD).noOcclusion());
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(STICKY, false)
                .setValue(SHORT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, STICKY, SHORT);
    }

    private BlockState getHeadState(BlockState state) {
        return Blocks.PISTON_HEAD.defaultBlockState()
                .setValue(PistonHeadBlock.FACING, state.getValue(FACING))
                .setValue(PistonHeadBlock.TYPE,
                        state.getValue(STICKY) ? PistonType.STICKY : PistonType.DEFAULT)
                .setValue(PistonHeadBlock.SHORT, state.getValue(SHORT));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getHeadState(state).getShape(level, pos, context);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getHeadState(state).getCollisionShape(level, pos, context);
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state,
            net.minecraft.world.entity.player.Player player) {
        super.playerWillDestroy(level, pos, state, player);
        if (level.isClientSide) return;

        Direction facing = state.getValue(FACING);
        BlockPos rodPos = pos.relative(facing.getOpposite());
        while (true) {
            BlockState rodState = level.getBlockState(rodPos);
            if (!(rodState.getBlock() instanceof PistonRod)
                    || rodState.getValue(PistonRod.FACING) != facing) break;
            level.removeBlock(rodPos, false);
            rodPos = rodPos.relative(facing.getOpposite());
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos,
            Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (level.isClientSide) return;

        Direction facing = state.getValue(FACING);
        BlockPos checkPos = pos.relative(facing.getOpposite());
        while (true) {
            BlockState rodState = level.getBlockState(checkPos);
            if (!(rodState.getBlock() instanceof PistonRod)
                    || rodState.getValue(PistonRod.FACING) != facing) break;
            checkPos = checkPos.relative(facing.getOpposite());
        }

        BlockState baseState = level.getBlockState(checkPos);
        if (baseState.getBlock() instanceof GenericPistonBlock piston) {
            piston.checkForMovement(level, checkPos, baseState);
        }
    }
}
