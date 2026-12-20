
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenPine extends WorldGenTree {

    public WorldGenPine(ITreeGenData tree) {
        super(tree, 6, 4);
    }

    @Override
    public Set<BlockPos> generateTrunk(Level level, RandomSource random, TreeBlockTypeLog wood, BlockPos startPos) {
        WorldGenHelper.generateTreeTrunk(
            level, random, wood, startPos, height, girth, 0, 0, null, 0
        );

        Set<BlockPos> branchEnds = new HashSet<>();

        for (int yBranch = 2; yBranch < height - 2; yBranch++) {
            branchEnds.addAll(WorldGenHelper.generateBranches(
                level,
                random,
                wood,
                startPos.offset(0, yBranch, 0),
                girth,
                0.05f,
                0.1f,
                Math.round((height - yBranch) * 0.25f),
                1,
                0.25f
            ));
        }

        return branchEnds;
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
                2 + girth,
                1,
                WorldGenHelper.EnumReplaceMode.AIR
            );
        }

        int leafSpawn = height + 1;
        float diameterChange = 1.25f / height;
        int leafSpawned = 2;

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 1.0f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        while (leafSpawn > 1) {
            WorldGenHelper.generateCylinderFromTreeStartPos(
                level, leaf, startPos.offset(0, leafSpawn--, 0),
                girth, 3 * diameterChange * leafSpawned + girth,
                1, WorldGenHelper.EnumReplaceMode.SOFT
            );

            WorldGenHelper.generateCylinderFromTreeStartPos(
                level, leaf, startPos.offset(0, leafSpawn--, 0),
                girth, 2 * diameterChange * leafSpawned + girth,
                1, WorldGenHelper.EnumReplaceMode.SOFT
            );

            leafSpawned += 2;
        }
    }
}
