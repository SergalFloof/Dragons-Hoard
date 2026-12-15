package dragonshoard.core.util;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class CoreBlockUtil {

    private CoreBlockUtil() {
    }

    public static List<ItemStack> getBlockDrops(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);

        if (level instanceof ServerLevel serverLevel) {
            return Block.getDrops(
                    state,
                    serverLevel,
                    pos,
                    level.getBlockEntity(pos));
        }

        return new ArrayList<>();
    }

    public static boolean isBreakableBlock(Level level, BlockPos pos) {
        return isBreakableBlock(level.getBlockState(pos), level, pos);
    }

    public static boolean isBreakableBlock(
            BlockState state,
            Level level,
            BlockPos pos) {

        return state.getDestroySpeed(level, pos) >= 0.0F;
    }

    public static boolean isReplaceableBlock(
            BlockState state,
            Level level,
            BlockPos pos) {

        return state.canBeReplaced()
                && state.getFluidState().isEmpty();
    }

    @Nullable
    public static BlockHitResult collisionRayTrace(
            BlockPos pos,
            Vec3 startVec,
            Vec3 endVec,
            AABB bounds) {

        return collisionRayTrace(
                pos,
                startVec,
                endVec,
                bounds.minX,
                bounds.minY,
                bounds.minZ,
                bounds.maxX,
                bounds.maxY,
                bounds.maxZ);
    }

    @Nullable
    public static BlockHitResult collisionRayTrace(
            BlockPos pos,
            Vec3 startVec,
            Vec3 endVec,
            double minX,
            double minY,
            double minZ,
            double maxX,
            double maxY,
            double maxZ) {

        AABB worldBounds = new AABB(
                minX + pos.getX(),
                minY + pos.getY(),
                minZ + pos.getZ(),
                maxX + pos.getX(),
                maxY + pos.getY(),
                maxZ + pos.getZ());

        Optional<Vec3> hit = worldBounds.clip(startVec, endVec);

        if (hit.isEmpty()) {
            return null;
        }

        Vec3 hitLocation = hit.get();

        double west = Math.abs(hitLocation.x - worldBounds.minX);
        double east = Math.abs(hitLocation.x - worldBounds.maxX);
        double down = Math.abs(hitLocation.y - worldBounds.minY);
        double up = Math.abs(hitLocation.y - worldBounds.maxY);
        double north = Math.abs(hitLocation.z - worldBounds.minZ);
        double south = Math.abs(hitLocation.z - worldBounds.maxZ);

        double nearest = Math.min(
                Math.min(Math.min(west, east), Math.min(down, up)),
                Math.min(north, south));

        Direction direction;

        if (nearest == west) {
            direction = Direction.WEST;
        } else if (nearest == east) {
            direction = Direction.EAST;
        } else if (nearest == down) {
            direction = Direction.DOWN;
        } else if (nearest == up) {
            direction = Direction.UP;
        } else if (nearest == north) {
            direction = Direction.NORTH;
        } else {
            direction = Direction.SOUTH;
        }

        return new BlockHitResult(
                hitLocation,
                direction,
                pos,
                false);
    }
    
    public static boolean canReplace(
            BlockState state,
            Level level,
            BlockPos pos) {

        return state.canBeReplaced()
                && state.getFluidState().isEmpty();
    }

    public static boolean canPlaceTree(
            BlockState blockState,
            Level level,
            BlockPos pos) {

        BlockPos downPos = pos.below();
        BlockState groundState = level.getBlockState(downPos);

        return !(groundState.canBeReplaced()
                && !blockState.getFluidState().isEmpty())
                && !groundState.is(net.minecraft.tags.BlockTags.LEAVES)
                && !groundState.is(net.minecraft.tags.BlockTags.LOGS);
    }

    @Nullable
    public static BlockPos getNextReplaceableUpPos(Level level, BlockPos pos) {
        int topY = level.getHeight(
                net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,
                pos.getX(),
                pos.getZ());

        BlockPos.MutableBlockPos mutablePos =
                new BlockPos.MutableBlockPos(pos.getX(), pos.getY(), pos.getZ());

        BlockState state = level.getBlockState(mutablePos);

        while (!canReplace(state, level, mutablePos)) {
            mutablePos.move(Direction.UP);

            if (mutablePos.getY() > topY) {
                return null;
            }

            state = level.getBlockState(mutablePos);
        }

        return mutablePos.below();
    }

    @Nullable
    public static BlockPos getNextSolidDownPos(Level level, BlockPos pos) {
        BlockPos.MutableBlockPos mutablePos =
                new BlockPos.MutableBlockPos(pos.getX(), pos.getY(), pos.getZ());

        BlockState state = level.getBlockState(mutablePos);

        while (canReplace(state, level, mutablePos)) {
            mutablePos.move(Direction.DOWN);

            if (mutablePos.getY() < level.getMinBuildHeight()) {
                return null;
            }

            state = level.getBlockState(mutablePos);
        }

        return mutablePos.above();
    }
}