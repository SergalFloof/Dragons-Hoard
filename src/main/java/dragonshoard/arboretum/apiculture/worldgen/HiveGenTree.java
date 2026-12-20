package dragonshoard.arboretum.apiculture.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

public class HiveGenTree extends HiveGen {

    @Override
    public boolean isValidLocation(Level level, BlockPos pos) {
        BlockPos posAbove = pos.above();
        BlockState blockStateAbove = level.getBlockState(posAbove);

        if (!isTreeBlock(blockStateAbove, level, posAbove)) {
            return false;
        }

        // Not a good location if right on top of something.
        BlockPos posBelow = pos.below();
        BlockState blockStateBelow = level.getBlockState(posBelow);

        return canReplace(blockStateBelow, level, posBelow);
    }

    @Override
    public BlockPos getPosForHive(Level level, int x, int z) {
        // Get the top block at this X/Z coordinate.
        int topY = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);

        if (topY <= 0) {
            return null;
        }

        BlockPos topPos = new BlockPos(x, topY - 1, z);
        BlockState blockState = level.getBlockState(topPos);

        if (!isTreeBlock(blockState, level, topPos)) {
            return null;
        }

        // Find the bottom of the tree's leaves and logs.
        BlockPos.MutableBlockPos pos = topPos.mutable();

        do {
            pos.move(Direction.DOWN);

            if (pos.getY() <= level.getMinBuildHeight()) {
                return null;
            }

            blockState = level.getBlockState(pos);

        } while (isTreeBlock(blockState, level, pos));

        return pos.immutable();
    }
}