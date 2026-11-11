
package dragonshoard.forestry.core.utils;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.SoundType;

public abstract class BlockUtil {

    private BlockUtil() {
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

    public static boolean tryPlantCocoaPod(Level level, BlockPos pos) {
        Direction facing = getValidPodFacing(level, pos);

        if (facing == null) {
            return false;
        }

        BlockState state = net.minecraft.world.level.block.Blocks.COCOA
                .defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, facing);

        return level.setBlock(pos, state, Block.UPDATE_ALL);
    }

    @Nullable
    public static Direction getValidPodFacing(Level level, BlockPos pos) {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            if (isValidPodLocation(level, pos, facing)) {
                return facing;
            }
        }

        return null;
    }

    public static boolean isValidPodLocation(
            Level level,
            BlockPos pos,
            Direction direction) {

        BlockPos supportPos = pos.relative(direction);

        if (!level.hasChunkAt(supportPos)) {
            return false;
        }

        BlockState state = level.getBlockState(supportPos);

        return state.is(BlockTags.JUNGLE_LOGS);
    }

    public static boolean isWoodSlabBlock(
            BlockState blockState,
            Block block,
            net.minecraft.world.level.BlockGetter world,
            BlockPos pos) {

        return !blockState.isAir()
                && block.defaultBlockState().is(BlockTags.WOODEN_SLABS);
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
                && !groundState.is(BlockTags.LEAVES)
                && !groundState.is(BlockTags.LOGS);
    }

    @Nullable
    public static BlockPos getNextReplaceableUpPos(Level level, BlockPos pos) {
        int topY = level.getHeight(
                Heightmap.Types.WORLD_SURFACE,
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

    public static boolean shouldSideBeRendered(
            BlockState blockState,
            net.minecraft.world.level.BlockGetter blockAccess,
            BlockPos pos,
            Direction side) {

        AABB bounds = blockState.getShape(
                blockAccess,
                pos).bounds();

        switch (side) {
            case DOWN:
                if (bounds.minY > 0.0D) {
                    return true;
                }
                break;

            case UP:
                if (bounds.maxY < 1.0D) {
                    return true;
                }
                break;

            case NORTH:
                if (bounds.minZ > 0.0D) {
                    return true;
                }
                break;

            case SOUTH:
                if (bounds.maxZ < 1.0D) {
                    return true;
                }
                break;

            case WEST:
                if (bounds.minX > 0.0D) {
                    return true;
                }
                break;

            case EAST:
                if (bounds.maxX < 1.0D) {
                    return true;
                }
                break;
        }

        BlockPos adjacentPos = pos.relative(side);
        BlockState adjacentState = blockAccess.getBlockState(adjacentPos);

        return !adjacentState.isFaceSturdy(
                blockAccess,
                adjacentPos,
                side.getOpposite());
    }

    public static boolean setBlockWithPlaceSound(
            Level level,
            BlockPos pos,
            BlockState blockState) {

        if (level.setBlock(pos, blockState, Block.UPDATE_ALL)) {
            playBlockSound(level, pos, blockState, false);
            return true;
        }

        return false;
    }

    public static boolean setBlockWithBreakSound(
            Level level,
            BlockPos pos,
            BlockState blockState,
            BlockState oldState) {

        if (level.setBlock(pos, blockState, Block.UPDATE_ALL)) {
            playBlockBreakEffect(level, pos, oldState);
            return true;
        }

        return false;
    }

    public static boolean setBlockToAirWithSound(
            Level level,
            BlockPos pos,
            BlockState oldState) {

        if (level.removeBlock(pos, false)) {
            playBlockBreakEffect(level, pos, oldState);
            return true;
        }

        return false;
    }

    private static void playBlockSound(
            Level level,
            BlockPos pos,
            BlockState state,
            boolean breaking) {

        SoundType sound = state.getSoundType();

        level.playSound(
                null,
                pos,
                breaking ? sound.getBreakSound() : sound.getPlaceSound(),
                SoundSource.BLOCKS,
                (sound.getVolume() + 1.0F) / 2.0F,
                sound.getPitch() * 0.8F);
    }

    private static void playBlockBreakEffect(
            Level level,
            BlockPos pos,
            BlockState oldState) {

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.levelEvent(
                    2001,
                    pos,
                    Block.getId(oldState));
        }

        playBlockSound(level, pos, oldState, true);
    }

    @Nullable
    public static <T extends Comparable<T>> Property<T> getProperty(
            Block block,
            String propertyName,
            Class<T> valueClass) {

        for (Property<?> property : block.getStateDefinition().getProperties()) {
            if (property.getName().equals(propertyName)
                    && valueClass.isAssignableFrom(property.getValueClass())) {

                @SuppressWarnings("unchecked")
                Property<T> matchingProperty = (Property<T>) property;

                return matchingProperty;
            }
        }

        return null;
    }
}
