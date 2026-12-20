
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenWenge extends WorldGenTree {

    public WorldGenWenge(ITreeGenData tree) {
        super(tree, 6, 2);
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

        Set<BlockPos> branchEnds = new HashSet<>();

        float branchSize = 3;
        int branchHeight = height + 1;

        while (branchHeight > 1) {
            branchEnds.addAll(WorldGenHelper.generateBranches(
                level,
                random,
                wood,
                startPos.offset(0, branchHeight, 0),
                girth,
                0.2f,
                0.2f,
                (int) branchSize,
                2,
                0.75f
            ));

            branchHeight--;
            branchSize += 0.5f;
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
        int leafSpawn = height + 1;

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 0.5f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 1.5f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 2.0f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        while (leafSpawn > 1) {
            WorldGenHelper.generateCylinderFromTreeStartPos(
                level, leaf, startPos.offset(0, leafSpawn--, 0),
                girth, 3.0f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
            );

            leafSpawn--;
        }

        for (BlockPos branchEnd : branchEnds) {
            WorldGenHelper.generateCircle(
                level,
                random,
                branchEnd,
                3,
                3,
                2,
                leaf,
                1.0f,
                WorldGenHelper.EnumReplaceMode.SOFT
            );
        }
    }
}
