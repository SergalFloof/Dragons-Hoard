package com.jiraiyah.morePistons.blocks;

import com.jiraiyah.morePistons.tileEntities.TileEntityMorePistons;
import com.jiraiyah.morePistons.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MorePistonsMovingBlock extends BaseEntityBlock {

    public MorePistonsMovingBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntities.MORE_PISTONS.get().create(pos, state);
    }

    @Override
	public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public boolean triggerEvent(
            BlockState state,
            Level level,
            BlockPos pos,
            int eventId,
            int eventParam) {

        super.triggerEvent(state, level, pos, eventId, eventParam);

        BlockEntity blockEntity = level.getBlockEntity(pos);

        return blockEntity != null
                && blockEntity.triggerEvent(eventId, eventParam);
    }

    @Override
    public void onRemove(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean isMoving) {

        if (!state.is(newState.getBlock())) {
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            net.minecraft.world.level.block.state.BlockState state,
            BlockEntityType<T> type) {

        return type == ModBlockEntities.MORE_PISTONS.get()
                ? (tickLevel, pos, tickState, blockEntity) ->
                        TileEntityMorePistons.tick(
                                tickLevel,
                                pos,
                                tickState,
                                (TileEntityMorePistons) blockEntity
                        )
                : null;
    }

}