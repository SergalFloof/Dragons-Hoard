package dragonshoard.pistons.blocks;

import dragonshoard.pistons.util.PistonMovePlan;
import dragonshoard.pistons.util.PistonMovePlan.PushedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class GravitationalPiston extends ExtendedPistonBlock {

    private final double launchStrength;

    public GravitationalPiston(boolean sticky) {
        this(sticky, 1.6D);
    }

    public GravitationalPiston(boolean sticky, double launchStrength) {
        super(sticky, 1);
        this.launchStrength = launchStrength;
    }

    @Override
    protected void onBeforeExtend(
            Level level,
            BlockPos basePos,
            Direction facing,
            int targetReach,
            List<PushedBlock> pushedBlocks) {

        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        BlockPos targetPos = basePos.relative(facing);
        for (int i = 0; i != getMaxPushLimit() + 1 && level.isInWorldBounds(targetPos); i++) {
            BlockState state = level.getBlockState(targetPos);
            if (PistonMovePlan.isPassable(state)) {
                if (!state.isAir() && state.canBeReplaced()) {
                    Block.dropResources(state, level, targetPos);
                    level.removeBlock(targetPos, false);
                }
                break;
            }
            targetPos = targetPos.relative(facing);
        }

        if (facing == Direction.UP) {
            launchFallingColumn(serverLevel, targetPos);
        }
        launchEntities(serverLevel, targetPos, facing);
    }

    private void launchFallingColumn(ServerLevel level, BlockPos openPos) {
        BlockPos cursor = openPos.below();
        for (int i = 0; i != getMaxPushLimit() && level.isInWorldBounds(cursor); i++) {
            BlockState state = level.getBlockState(cursor);
            if (!(state.getBlock() instanceof FallingBlock)
                    || state.isAir()
                    || !state.getFluidState().isEmpty()
                    || state.getDestroySpeed(level, cursor) < 0.0F) {
                break;
            }

            level.removeBlock(cursor, false);
            FallingBlockEntity falling = FallingBlockEntity.fall(level, cursor, state);
            falling.setPos(openPos.getX() + 0.5D, openPos.getY() + 0.5D, openPos.getZ() + 0.5D);
            falling.setDeltaMovement(falling.getDeltaMovement().add(0.0D, 0.25D + i * 0.08D, 0.0D));
            falling.time = 1;
            level.addFreshEntity(falling);

            cursor = cursor.below();
        }
    }

    private void launchEntities(ServerLevel level, BlockPos targetPos, Direction facing) {
        AABB area = new AABB(targetPos).inflate(0.15D);
        List<Entity> entities = level.getEntities((Entity) null, area, Entity::isAlive);

        for (Entity entity : entities) {
            Vec3 motion = entity.getDeltaMovement();
            entity.setDeltaMovement(
                    motion.x + facing.getStepX() * launchStrength,
                    motion.y + facing.getStepY() * launchStrength,
                    motion.z + facing.getStepZ() * launchStrength
            );
            entity.hurtMarked = true;
        }
    }
}
