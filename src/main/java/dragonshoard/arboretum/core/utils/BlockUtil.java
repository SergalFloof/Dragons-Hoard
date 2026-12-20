
package dragonshoard.arboretum.core.utils;

import javax.annotation.Nullable;

import dragonshoard.arboretum.arboriculture.blocks.BlockForestryLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public abstract class BlockUtil {

    private BlockUtil() {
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

        return isPodSupport(state);
    }

    public static boolean isWoodSlabBlock(
            BlockState blockState,
            Block block,
            net.minecraft.world.level.BlockGetter world,
            BlockPos pos) {

        return !blockState.isAir()
                && block.defaultBlockState().is(BlockTags.WOODEN_SLABS);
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
    
    public static boolean isPodSupport(BlockState state) {
        return state.is(BlockTags.JUNGLE_LOGS)
                || state.getBlock() instanceof BlockForestryLog<?>;
    }
}
