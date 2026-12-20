
package dragonshoard.arboretum.apiculture.worldgen;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

public class HiveGenGround extends HiveGen {

    private final Set<Block> groundBlocks = new HashSet<>();

    public HiveGenGround(Block... groundBlocks) {
        for (Block block : groundBlocks) {
            this.groundBlocks.add(block);
        }
    }

    @Override
    public boolean isValidLocation(Level level, BlockPos pos) {
        BlockState groundBlockState = level.getBlockState(pos.below());
        return groundBlocks.contains(groundBlockState.getBlock());
    }

    @Override
    public BlockPos getPosForHive(Level level, int x, int z) {
        // Find the top position at this X/Z coordinate.
        int topY = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);

        if (topY == 0) {
            return null;
        }

        BlockPos.MutableBlockPos pos =
                new BlockPos.MutableBlockPos(x, topY, z);

        BlockState blockState = level.getBlockState(pos);

        while (isTreeBlock(blockState, level, pos)
                || canReplace(blockState, level, pos)) {
            pos.move(Direction.DOWN);

            if (pos.getY() <= 0) {
                return null;
            }

            blockState = level.getBlockState(pos);
        }

        return pos.above();
    }
}
