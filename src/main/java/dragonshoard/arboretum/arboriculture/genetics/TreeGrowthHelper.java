
package dragonshoard.arboretum.arboriculture.genetics;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.arboriculture.ITree;
import dragonshoard.arboretum.api.arboriculture.ITreeGenome;
import dragonshoard.arboretum.arboriculture.tiles.TileSapling;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class TreeGrowthHelper {

    @Nullable
    public static BlockPos canGrow(
            Level level,
            ITreeGenome genome,
            BlockPos pos,
            int expectedGirth,
            int expectedHeight) {

        BlockPos growthPos = hasSufficientSaplingsAroundSapling(
                genome,
                level,
                pos,
                expectedGirth
        );

        if (growthPos == null) {
            return null;
        }

        if (!hasRoom(level, growthPos, expectedGirth, expectedHeight)) {
            return null;
        }

        return growthPos;
    }

    private static boolean hasRoom(
            Level level,
            BlockPos pos,
            int expectedGirth,
            int expectedHeight) {

        return checkArea(
                level,
                pos.above(),
                expectedGirth,
                expectedHeight + 1,
                expectedGirth
        );
    }

    private static boolean checkArea(
            Level level,
            BlockPos start,
            int width,
            int height,
            int depth) {

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                for (int z = 0; z < depth; z++) {
                    BlockPos checkPos = start.offset(x, y, z);
                    BlockState blockState = level.getBlockState(checkPos);

                    if (!blockState.canBeReplaced()) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    /**
     * Checks an area for saplings.
     * If saplings need to be 2x2, 3x3, etc., it checks all configurations
     * in which the supplied position is included in that area.
     *
     * Uses a knownSaplings cache to avoid checking the same saplings
     * multiple times.
     */
    @Nullable
    private static BlockPos hasSufficientSaplingsAroundSapling(
            ITreeGenome genome,
            Level level,
            BlockPos saplingPos,
            int expectedGirth) {

        final int offset = expectedGirth - 1;
        final Map<BlockPos, Boolean> knownSaplings =
                new HashMap<>((expectedGirth * 2 - 1) * (expectedGirth * 2 - 1));

        for (int x = -offset; x <= 0; x++) {
            for (int z = -offset; z <= 0; z++) {
                BlockPos startPos = saplingPos.offset(x, 0, z);

                if (checkForSaplings(
                        genome,
                        level,
                        startPos,
                        expectedGirth,
                        knownSaplings
                )) {
                    return startPos;
                }
            }
        }

        return null;
    }

    private static boolean checkForSaplings(
            ITreeGenome genome,
            Level level,
            BlockPos startPos,
            int girth,
            Map<BlockPos, Boolean> knownSaplings) {

        for (int x = 0; x < girth; x++) {
            for (int z = 0; z < girth; z++) {
                BlockPos checkPos = startPos.offset(x, 0, z);

                boolean isSapling = knownSaplings.computeIfAbsent(
                        checkPos,
                        key -> isSapling(genome, level, key)
                );

                if (!isSapling) {
                    return false;
                }
            }
        }

        return true;
    }

    private static boolean isSapling(
            ITreeGenome genome,
            Level level,
            BlockPos pos) {

        if (!level.hasChunkAt(pos) || level.isEmptyBlock(pos)) {
            return false;
        }

        TileSapling sapling = CoreBlockEntityUtil.getTile(
                level,
                pos,
                TileSapling.class
        );

        if (sapling == null) {
            return false;
        }

        ITree tree = sapling.getTree();

        return tree != null
                && tree.getGenome()
                .getPrimary()
                .getUID()
                .equals(genome.getPrimary().getUID());
    }
}
