
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenMahogany extends WorldGenTree {

    public WorldGenMahogany(ITreeGenData tree) {
        super(tree, 12, 6);
    }

    @Override
    public Set<BlockPos> generateTrunk(Level level, RandomSource random, TreeBlockTypeLog wood, BlockPos startPos) {
        WorldGenHelper.generateTreeTrunk(
            level, random, wood, startPos, height, girth, 0, 0.6f, null, 0
        );

        WorldGenHelper.generateSupportStems(
            wood, level, random, startPos, height, girth, 0.4f, 0.4f
        );

        Set<BlockPos> branchEnds = new HashSet<>();

        for (int yBranch = height - 4; yBranch < height - 2; yBranch++) {
            branchEnds.addAll(WorldGenHelper.generateBranches(
                level,
                random,
                wood,
                startPos.offset(0, yBranch, 0),
                girth,
                0.15f,
                0.25f,
                Math.round((height - yBranch) * 0.5f),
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
                2,
                WorldGenHelper.EnumReplaceMode.AIR
            );
        }

        int leafSpawn = height + 1;

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 1.5f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 2.0f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 3.0f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 3.0f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn, 0),
            girth, 2.0f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );
    }
}
