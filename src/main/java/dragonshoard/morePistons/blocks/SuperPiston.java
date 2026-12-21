package com.jiraiyah.morePistons.blocks;

import com.jiraiyah.morePistons.reference.Configurations;
import com.jiraiyah.morePistons.tileEntities.TileEntityMorePistons;
import com.jiraiyah.morePistons.init.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.TripWireHookBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SuperPiston extends GenericPistonBlock {

    public SuperPiston(
            boolean isSticky,
            String texturePrefix,
            int length,
            String name) {

        super(isSticky, "super_" + texturePrefix, length, name);
    }

    @Override
    public int getMaxBlockMove() {
        return Configurations.SUPER_PISTON_ROW.get();
    }

    /**
     * Collects the blocks in front of the piston before movement.
     * The movement distance is reduced for each empty space encountered.
     */
    protected List<EMoveInfosExtend> getListOrigin(
            Level level,
            BlockPos pos,
            Direction facing,
            int openedLength) {

        List<EMoveInfosExtend> blocks = new ArrayList<>();
        int remaining = openedLength;
        BlockPos cursor = pos;

        for (int i = 0; i < openedLength + getMaxBlockMove()
                && remaining > 0; i++) {

            cursor = cursor.relative(facing);

            if (cursor.getY() < level.getMinBuildHeight()
                    || cursor.getY() >= level.getMaxBuildHeight()) {
                break;
            }

            BlockState state = level.getBlockState(cursor);

            if (isEmptyBlock(state, level, cursor)) {
                remaining--;
                continue;
            }

            if (!isMovableBlock(state, level, cursor)) {
                break;
            }

            blocks.add(new EMoveInfosExtend(state, cursor, remaining));
        }

        // The original implementation processed the farthest blocks first
        // when calculating their attached blocks and destinations.
        Collections.reverse(blocks);
        return blocks;
    }

    /**
     * Collects eligible blocks above the main moving blocks.
     */
    protected List<EMoveInfosExtend> getListUpBlocks(
            List<EMoveInfosExtend> blocksOrigin,
            Level level,
            Direction facing) {

        List<EMoveInfosExtend> blocksTop = new ArrayList<>();
        Set<BlockPos> collected = new HashSet<>();

        if (facing.getAxis().isVertical()) {
            return blocksTop;
        }

        for (EMoveInfosExtend origin : blocksOrigin) {
            BlockPos abovePos = origin.pos.above();
            BlockState aboveState = level.getBlockState(abovePos);

            
            // The legacy super piston broke doors and beds instead of
            // moving only one half of these multiblock structures.
            if (aboveState.getBlock() instanceof DoorBlock
                    || aboveState.getBlock() instanceof BedBlock) {
                level.destroyBlock(abovePos, true);
                continue;
            }

            if (aboveState.isAir()
                    || aboveState.is(Blocks.MOVING_PISTON)
                    || aboveState.is(ModBlocks.MOVING_BLOCK.get())
                    || aboveState.getBlock() instanceof PistonRod
                    || aboveState.getBlock() instanceof PistonExtension
                    || aboveState.getBlock() instanceof LadderBlock
                    || aboveState.getBlock() instanceof ButtonBlock
                    || aboveState.getBlock() instanceof TripWireHookBlock) {
                continue;
            }

            // Only top-mounted attachments travel with the moving block.
            if (aboveState.getBlock() instanceof TorchBlock
                    && aboveState.hasProperty(
                            BlockStateProperties.HORIZONTAL_FACING)) {
                continue;
            }

            if (aboveState.getBlock() instanceof LeverBlock
                    && (!aboveState.hasProperty(BlockStateProperties.ATTACH_FACE)
                    || aboveState.getValue(BlockStateProperties.ATTACH_FACE)
                    != AttachFace.FLOOR)) {
                continue;
            }

            if (aboveState.getBlock() instanceof TrapDoorBlock
                    && aboveState.getValue(BlockStateProperties.OPEN)) {
                continue;
            }

            if (!isMovableBlock(aboveState, level, abovePos)) {
                continue;
            }

            if (!hasClearMovementPath(
                    level, abovePos, facing, origin.move)) {
                continue;
            }

            if (collected.add(abovePos)) {
                blocksTop.add(
                        new EMoveInfosExtend(
                                aboveState, abovePos, origin.move));
            }
        }

        return blocksTop;
    }

    /**
     * Collects supported wall-mounted attachments beside moving blocks.
     */
    protected List<EMoveInfosExtend> getListNextBlocks(
            List<EMoveInfosExtend> blocksOrigin,
            Level level,
            Direction facing) {

        List<EMoveInfosExtend> blocksNext = new ArrayList<>();
        Set<BlockPos> collected = new HashSet<>();

        for (EMoveInfosExtend origin : blocksOrigin) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                if (side == facing || side == facing.getOpposite()) {
                    continue;
                }

                BlockPos attachedPos = origin.pos.relative(side);
                BlockState attachedState =
                        level.getBlockState(attachedPos);

                if (!isSupportedAttachment(attachedState, side)) {
                    continue;
                }

                if (!hasClearMovementPath(
                        level, attachedPos, facing, origin.move)) {
                    continue;
                }

                if (collected.add(attachedPos)) {
                    blocksNext.add(
                            new EMoveInfosExtend(
                                    attachedState, attachedPos, origin.move));
                }
            }
        }

        return blocksNext;
    }

    /**
     * Checks whether a block is one of the attachment types handled by
     * the original super piston.
     */
    protected boolean isSupportedAttachment(
            BlockState state,
            Direction side) {

        Block block = state.getBlock();

        if (!(block instanceof LadderBlock)
                && !(block instanceof ButtonBlock)
                && !(block instanceof TripWireHookBlock)
                && !(block instanceof TorchBlock)
                && !(block instanceof LeverBlock)
                && !(block instanceof TrapDoorBlock)) {
            return false;
        }

        if (block instanceof TorchBlock) {
            return state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                    && state.getValue(
                            BlockStateProperties.HORIZONTAL_FACING) == side;
        }

        if (block instanceof LadderBlock
                || block instanceof ButtonBlock
                || block instanceof TripWireHookBlock
                || block instanceof LeverBlock) {

            DirectionProperty facingProperty =
                    getFacingProperty(state);

            return facingProperty != null
                    && state.getValue(facingProperty) == side;
        }

        if (block instanceof TrapDoorBlock) {
            return state.hasProperty(
                    BlockStateProperties.HORIZONTAL_FACING)
                    && state.getValue(
                            BlockStateProperties.HORIZONTAL_FACING) == side;
        }

        return false;
    }

    private DirectionProperty getFacingProperty(BlockState state) {
        if (state.hasProperty(BlockStateProperties.FACING)) {
            return BlockStateProperties.FACING;
        }

        if (state.hasProperty(
                BlockStateProperties.HORIZONTAL_FACING)) {
            return BlockStateProperties.HORIZONTAL_FACING;
        }

        return null;
    }

    /**
     * Verifies that the attachment can travel the same distance as its
     * supporting block without running into another obstruction.
     */
    protected boolean hasClearMovementPath(
            Level level,
            BlockPos source,
            Direction facing,
            int distance) {

        BlockPos cursor = source;

        for (int i = 0; i < distance; i++) {
            cursor = cursor.relative(facing);

            if (cursor.getY() < level.getMinBuildHeight()
                    || cursor.getY() >= level.getMaxBuildHeight()) {
                return false;
            }

            BlockState state = level.getBlockState(cursor);

            if (!isEmptyBlock(state, level, cursor)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Creates a moving-block entity for an attachment at its destination.
     */
    protected void moveAttachment(
            Level level,
            EMoveInfosExtend attachment,
            Direction facing,
            boolean extending) {

        BlockPos destination =
                attachment.pos.relative(facing, attachment.move);

        level.setBlock(
                destination,
                ModBlocks.MOVING_BLOCK.get().defaultBlockState(),
                Block.UPDATE_ALL
        );

        if (level.getBlockEntity(destination)
                instanceof TileEntityMorePistons moving) {

            moving.setMovementData(
                    attachment.state,
                    facing,
                    extending,
                    false,
                    attachment.move,
                    false
            );
        }
    }

    @Override
    protected void extend(
            Level level,
            BlockPos pos,
            Direction facing,
            int openedLength) {

        List<EMoveInfosExtend> blocksOrigin =
                getListOrigin(level, pos, facing, openedLength);

        List<EMoveInfosExtend> blocksTop =
                getListUpBlocks(blocksOrigin, level, facing);

        List<EMoveInfosExtend> blocksNext =
                getListNextBlocks(blocksOrigin, level, facing);

        /*
         * Remove attachments before the base piston starts moving blocks.
         * Otherwise, the base movement can overwrite them.
         */
        for (EMoveInfosExtend attachment : blocksTop) {
            level.removeBlock(attachment.pos, false);
        }

        for (EMoveInfosExtend attachment : blocksNext) {
            level.removeBlock(attachment.pos, false);
        }

        super.extend(level, pos, facing, openedLength);

        for (EMoveInfosExtend attachment : blocksTop) {
            moveAttachment(level, attachment, facing, true);
        }

        for (EMoveInfosExtend attachment : blocksNext) {
            moveAttachment(level, attachment, facing, true);
        }
    }

    @Override
    protected void retractSticky(
            Level level,
            BlockPos movingPos,
            Direction facing,
            int currentLength) {

        if (!isSticky() || currentLength <= 0) {
            return;
        }

        BlockPos sourcePos =
                movingPos.relative(facing, currentLength + 1);

        BlockState sourceState = level.getBlockState(sourcePos);

        if (sourceState.isAir()
                || !isMovableBlock(sourceState, level, sourcePos)) {
            super.retractSticky(
                    level, movingPos, facing, currentLength);
            return;
        }

        /*
         * Find attachments before the ordinary sticky retraction removes
         * the source block.
         */
        List<EMoveInfosExtend> sourceBlock = new ArrayList<>();
        sourceBlock.add(
                new EMoveInfosExtend(sourceState, sourcePos, currentLength));

        List<EMoveInfosExtend> blocksTop =
                getListUpBlocks(
                        sourceBlock, level, facing.getOpposite());

        List<EMoveInfosExtend> blocksNext =
                getListNextBlocks(
                        sourceBlock, level, facing.getOpposite());

        for (EMoveInfosExtend attachment : blocksTop) {
            level.removeBlock(attachment.pos, false);
        }

        for (EMoveInfosExtend attachment : blocksNext) {
            level.removeBlock(attachment.pos, false);
        }

        super.retractSticky(
                level, movingPos, facing, currentLength);

        for (EMoveInfosExtend attachment : blocksTop) {
            moveAttachment(
                    level, attachment, facing.getOpposite(), false);
        }

        for (EMoveInfosExtend attachment : blocksNext) {
            moveAttachment(
                    level, attachment, facing.getOpposite(), false);
        }
    }

    @Override
    public boolean isMovableBlock(
            BlockState state,
            Level level,
            BlockPos pos) {

        return super.isMovableBlock(state, level, pos);
    }
}