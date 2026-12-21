package dragonshoard.pistons.blocks;

import dragonshoard.config.Configurations;
import dragonshoard.pistons.util.PistonMovePlan;
import dragonshoard.pistons.util.PistonMovePlan.PushedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.TripWireHookBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SuperPiston extends ExtendedPistonBlock {

    public SuperPiston(boolean sticky, int maxReach) {
        super(sticky, maxReach);
    }

    @Override
    public int getMaxPushLimit() {
        return Configurations.SUPER_PISTON_ROW.get();
    }

    @Override
    protected void onBeforeExtend(
            Level level,
            BlockPos basePos,
            Direction facing,
            int targetReach,
            List<PushedBlock> pushedBlocks) {

        List<PushedBlock> attachments = collectAttachments(level, pushedBlocks, facing);
        if (!attachments.isEmpty()) {
            spawnMovingBlocks(level, facing, attachments, true);
        }
    }

    @Override
    protected void pullStickyBlocks(Level level, BlockPos basePos, Direction facing, int currentReach) {
        BlockPos grabPos = basePos.relative(facing, currentReach + 1);
        if (!level.isInWorldBounds(grabPos)) {
            return;
        }

        BlockState grabbedState = level.getBlockState(grabPos);
        if (PistonMovePlan.isPassable(grabbedState)
                || !PistonMovePlan.canPushBlock(level, grabPos, grabbedState)) {
            return;
        }

        List<PushedBlock> primary = List.of(new PushedBlock(grabPos, grabbedState, currentReach));
        List<PushedBlock> attachments = collectAttachments(level, primary, facing.getOpposite());

        super.pullStickyBlocks(level, basePos, facing, currentReach);

        if (!attachments.isEmpty()) {
            spawnMovingBlocks(level, facing.getOpposite(), attachments, false);
        }
    }

    private List<PushedBlock> collectAttachments(
            Level level,
            List<PushedBlock> carriers,
            Direction moveDirection) {

        List<PushedBlock> attachments = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();

        for (PushedBlock carrier : carriers) {
            // Check block resting directly on top when moving horizontally
            if (moveDirection.getAxis().isHorizontal()) {
                BlockPos abovePos = carrier.origin().above();
                BlockState aboveState = level.getBlockState(abovePos);

                if (aboveState.getBlock() instanceof DoorBlock || aboveState.getBlock() instanceof BedBlock) {
                    level.destroyBlock(abovePos, true);
                } else if (isTopAttachment(level, abovePos, aboveState)
                        && isPathClear(level, abovePos, moveDirection, carrier.travelDistance())
                        && seen.add(abovePos)) {
                    attachments.add(new PushedBlock(abovePos, aboveState, carrier.travelDistance()));
                }
            }

            // Check wall-mounted attachments on perpendicular horizontal faces
            for (Direction side : Direction.Plane.HORIZONTAL) {
                if (side == moveDirection || side == moveDirection.getOpposite()) {
                    continue;
                }
                BlockPos sidePos = carrier.origin().relative(side);
                BlockState sideState = level.getBlockState(sidePos);

                if (isWallAttachment(sideState, side)
                        && isPathClear(level, sidePos, moveDirection, carrier.travelDistance())
                        && seen.add(sidePos)) {
                    attachments.add(new PushedBlock(sidePos, sideState, carrier.travelDistance()));
                }
            }
        }

        return attachments;
    }

    private boolean isTopAttachment(Level level, BlockPos pos, BlockState state) {
        if (state.isAir() || state.getBlock() instanceof PistonRod || state.getBlock() instanceof PistonExtension) {
            return false;
        }
        if (state.getBlock() instanceof TorchBlock && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return false;
        }
        if (state.getBlock() instanceof LeverBlock
                && (!state.hasProperty(BlockStateProperties.ATTACH_FACE)
                || state.getValue(BlockStateProperties.ATTACH_FACE) != AttachFace.FLOOR)) {
            return false;
        }
        if (state.getBlock() instanceof TrapDoorBlock && state.getValue(BlockStateProperties.OPEN)) {
            return false;
        }
        return PistonMovePlan.canPushBlock(level, pos, state);
    }

    private boolean isWallAttachment(BlockState state, Direction side) {
        Block block = state.getBlock();
        if (block instanceof TorchBlock || block instanceof TrapDoorBlock) {
            return state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                    && state.getValue(BlockStateProperties.HORIZONTAL_FACING) == side;
        }
        if (block instanceof LadderBlock || block instanceof ButtonBlock
                || block instanceof TripWireHookBlock || block instanceof LeverBlock) {
            if (state.hasProperty(BlockStateProperties.FACING)) {
                return state.getValue(BlockStateProperties.FACING) == side;
            }
            if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                return state.getValue(BlockStateProperties.HORIZONTAL_FACING) == side;
            }
        }
        return false;
    }

    private boolean isPathClear(Level level, BlockPos start, Direction dir, int steps) {
        BlockPos cursor = start;
        for (int i = 0; i != steps; i++) {
            cursor = cursor.relative(dir);
            if (!level.isInWorldBounds(cursor) || !PistonMovePlan.isPassable(level.getBlockState(cursor))) {
                return false;
            }
        }
        return true;
    }
}