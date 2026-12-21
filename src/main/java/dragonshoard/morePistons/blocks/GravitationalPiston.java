package com.jiraiyah.morePistons.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class GravitationalPiston extends GenericPistonBlock {

    public double power = 1.5D;

    public GravitationalPiston(boolean isSticky, String name) {
        super(isSticky, "gravi_", 1, name);
    }

    @Override
    protected void extend(
            Level level,
            BlockPos pos,
            Direction facing,
            int openedLength) {

        /*
         * Find the first empty position beyond the current piston chain.
         * Falling blocks above the piston can then be launched upward.
         */
        BlockPos cursor = pos;
        int distance = 0;

        while (distance < openedLength + getMaxBlockMove()) {
            cursor = cursor.relative(facing);
            distance++;

            if (cursor.getY() < level.getMinBuildHeight()
                    || cursor.getY() >= level.getMaxBuildHeight()) {
                break;
            }

            BlockState state = level.getBlockState(cursor);

            if (isEmptyBlock(state, level, cursor)) {
                dropMobilityFlag1(state, level, cursor);
                break;
            }
        }

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            launchFallingBlocks(serverLevel, pos, facing, cursor);
            launchNearbyEntities(serverLevel, cursor, facing);
        }

        super.extend(level, pos, facing, openedLength);
    }

    /**
     * Launches a vertical column of falling blocks when the piston faces up.
     */
    private void launchFallingBlocks(
            ServerLevel level,
            BlockPos pistonPos,
            Direction facing,
            BlockPos targetPos) {

        if (facing != Direction.UP) {
            return;
        }

        BlockPos cursor = targetPos.below();
        int launched = 0;

        while (launched < getMaxBlockMove()) {
            BlockState state = level.getBlockState(cursor);

            if (!(state.getBlock() instanceof FallingBlock)
                    || state.isAir()) {
                break;
            }

            if (!state.getFluidState().isEmpty()
                    || state.getDestroySpeed(level, cursor) < 0.0F) {
                break;
            }

            level.removeBlock(cursor, false);

            FallingBlockEntity fallingEntity =
                    FallingBlockEntity.fall(level, cursor, state);

            fallingEntity.setPos(
                    targetPos.getX() + 0.5D,
                    targetPos.getY() + 0.5D,
                    targetPos.getZ() + 0.5D
            );

            fallingEntity.setDeltaMovement(
                    fallingEntity.getDeltaMovement().add(
                            0.0D,
                            power - 1.5D + launched * 0.1D,
                            0.0D
                    )
            );

            fallingEntity.time = 1;
            level.addFreshEntity(fallingEntity);

            cursor = cursor.below();
            launched++;
        }
    }

    /**
     * Applies the gravitational piston's directional force to nearby entities.
     */
    private void launchNearbyEntities(
            ServerLevel level,
            BlockPos targetPos,
            Direction facing) {

        AABB area = new AABB(targetPos);

        List<Entity> entities = level.getEntities(
                (Entity) null,
                area,
                entity -> entity.isAlive()
        );

        for (Entity entity : entities) {
            Vec3 motion = entity.getDeltaMovement();

            double x = motion.x + facing.getStepX() * power * 7.0D;
            double y = motion.y + facing.getStepY() * power;
            double z = motion.z + facing.getStepZ() * power * 7.0D;

            entity.setDeltaMovement(x, y, z);
            entity.hurtMarked = true;
        }
    }
}