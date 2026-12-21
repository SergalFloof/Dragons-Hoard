package dragonshoard.pistons.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.PushReaction;

import dragonshoard.pistons.blocks.ExtendedPistonBlock;
import dragonshoard.pistons.blocks.PistonExtension;
import dragonshoard.pistons.blocks.PistonRod;
import dragonshoard.registry.BlockReg;

import java.util.ArrayList;
import java.util.List;

public record PistonMovePlan(int targetReach, List<PushedBlock> pushedBlocks) {

    public record PushedBlock(BlockPos origin, BlockState state, int travelDistance) {}

    public static PistonMovePlan computeExtendPlan(
            Level level,
            BlockPos basePos,
            Direction facing,
            int maxReach,
            int maxPushBlocks) {

        List<BlockPos> chain = new ArrayList<>();
        BlockPos scan = basePos;

        // First scan out to maxReach to see if an active moving block is in the way
        for (int step = 1; step <= maxReach; step++) {
            scan = scan.relative(facing);
            if (!level.isInWorldBounds(scan)) {
                break;
            }
            BlockState state = level.getBlockState(scan);
            if (state.is(BlockReg.MOVING_BLOCK.get()) || state.is(Blocks.MOVING_PISTON)) {
                return new PistonMovePlan(-1, List.of());
            }
        }

        // Walk forward up to maxReach + maxPushBlocks to determine how far the head can open
        int openSteps = 0;
        int blocksQueued = 0;
        BlockPos cursor = basePos;

        for (int i = 0; i < maxReach + maxPushBlocks && openSteps < maxReach; i++) {
            cursor = cursor.relative(facing);
            if (!level.isInWorldBounds(cursor)) {
                break;
            }

            BlockState state = level.getBlockState(cursor);

            // Existing aligned rods/head count as already-open reach
            if (isAlignedArm(state, facing)) {
                openSteps++;
                continue;
            }

            if (isPassable(state)) {
                openSteps++;
                continue;
            }

            if (!canPushBlock(level, cursor, state) || blocksQueued >= maxPushBlocks) {
                break;
            }

            chain.add(cursor);
            blocksQueued++;
        }

        if (openSteps <= 0) {
            return new PistonMovePlan(0, List.of());
        }

        // Compute how far each queued block actually shifts forward
        List<PushedBlock> moves = new ArrayList<>();
        int remainingShift = openSteps;
        BlockPos prevPos = basePos;

        for (BlockPos blockPos : chain) {
            // Subtract empty cells between the previous element and this block
            int gap = Math.abs(
                    (blockPos.getX() - prevPos.getX())
                    + (blockPos.getY() - prevPos.getY())
                    + (blockPos.getZ() - prevPos.getZ())
            ) - 1;

            remainingShift = Math.max(0, remainingShift - gap);
            if (remainingShift > 0) {
                moves.add(new PushedBlock(blockPos, level.getBlockState(blockPos), remainingShift));
            }
            prevPos = blockPos;
        }

        return new PistonMovePlan(openSteps, moves);
    }

    public static boolean isAlignedArm(BlockState state, Direction facing) {
        if (state.getBlock() instanceof PistonRod) {
            return state.getValue(PistonRod.FACING) == facing;
        }
        if (state.getBlock() instanceof PistonExtension) {
            return state.getValue(PistonExtension.FACING) == facing;
        }
        return false;
    }

    public static boolean isPassable(BlockState state) {
        return state.isAir() || state.canBeReplaced() || !state.getFluidState().isEmpty();
    }

    public static boolean canPushBlock(Level level, BlockPos pos, BlockState state) {
        if (isPassable(state)) {
            return true;
        }
        Block block = state.getBlock();
        if (block instanceof ExtendedPistonBlock) {
            return !state.getValue(BlockStateProperties.EXTENDED);
        }
        if (block == Blocks.PISTON || block == Blocks.STICKY_PISTON) {
            return !state.getValue(BlockStateProperties.EXTENDED);
        }
        if (block instanceof PistonRod || block instanceof PistonExtension) {
            return false;
        }
        if (state.is(Blocks.OBSIDIAN)
                || state.is(Blocks.MOVING_PISTON)
                || state.is(BlockReg.MOVING_BLOCK.get())
                || state.getPistonPushReaction() == PushReaction.BLOCK
                || state.getPistonPushReaction() == PushReaction.IGNORE
                || state.getDestroySpeed(level, pos) < 0.0F) {
            return false;
        }
        return level.getBlockEntity(pos) == null;
    }
}
