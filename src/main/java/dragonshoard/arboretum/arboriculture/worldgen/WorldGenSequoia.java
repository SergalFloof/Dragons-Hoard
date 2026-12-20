
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenSequoia extends WorldGenTree {

    public WorldGenSequoia(ITreeGenData tree) {
        this(tree, 20, 5);
    }

    protected WorldGenSequoia(ITreeGenData tree, int baseHeight, int heightVariation) {
        super(tree, baseHeight, heightVariation);
    }

    @Override
    public Set<BlockPos> generateTrunk(
        Level level,
        RandomSource random,
        TreeBlockTypeLog wood,
        BlockPos startPos
    ) {
        WorldGenHelper.generateTreeTrunk(
            level, random, wood, startPos, height, girth, 0, 0, null, 0
        );

        WorldGenHelper.generateSupportStems(
            wood, level, random, startPos, height, girth, 0.4f, 0.4f
        );

        int topHeight = height / 3 + random.nextInt(height / 6);

        Set<BlockPos> branchCoords = new HashSet<>();

        for (int yBranch = topHeight; yBranch < height; yBranch++) {
            int branchLength = Math.round(height - yBranch) / 2;
            if (branchLength > 4) {
                branchLength = 4;
            }

            branchCoords.addAll(WorldGenHelper.generateBranches(
                level,
                random,
                wood,
                startPos.offset(0, yBranch, 0),
                girth,
                0.05f,
                0.25f,
                branchLength,
                1,
                0.5f
            ));
        }

        return branchCoords;
    }

    @Override
    protected void generateLeaves(
        Level level,
        RandomSource random,
        TreeBlockTypeLeaf leaf,
        List<BlockPos> branchEnds,
        BlockPos startPos
    ) {
        for (BlockPos branchEnd : branchEnds) {
            WorldGenHelper.generateCylinderFromPos(
                level,
                leaf,
                branchEnd,
                1.0f + girth,
                1,
                WorldGenHelper.EnumReplaceMode.AIR
            );
        }

        int leafSpawn = height + 2;

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 1 + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 1 + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        int topHeight = height / 3 + random.nextInt(height / 6);

        while (leafSpawn > topHeight) {
            WorldGenHelper.generateCylinderFromTreeStartPos(
                level, leaf, startPos.offset(0, leafSpawn--, 0),
                girth, 1 + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
            );
        }

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn, 0),
            girth, girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );
    }
}
