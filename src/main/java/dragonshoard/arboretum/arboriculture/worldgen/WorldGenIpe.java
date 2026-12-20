
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenIpe extends WorldGenTree {

    public WorldGenIpe(ITreeGenData tree) {
        super(tree, 6, 4);
    }

    @Override
    public Set<BlockPos> generateTrunk(Level level, RandomSource random, TreeBlockTypeLog wood, BlockPos startPos) {
        WorldGenHelper.generateTreeTrunk(
            level, random, wood, startPos, height, girth, 0, 0, null, 0
        );

        int trunkSpawn = height - 2;
        float adjustedGirth = girth * 0.65f;

        Set<BlockPos> branchCoords = new HashSet<>();

        while (trunkSpawn > 2) {
            int radius = Math.round(adjustedGirth * (height - trunkSpawn) / 1.5f);

            branchCoords.addAll(WorldGenHelper.generateBranches(
                level,
                random,
                wood,
                startPos.offset(0, trunkSpawn, 0),
                girth,
                0.25f,
                0.25f,
                radius,
                2,
                1.0f
            ));

            trunkSpawn -= 2;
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
        int leafSpawn = height + 1;
        float adjustedGirth = girth * 0.65f;

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level,
            leaf,
            startPos.offset(0, leafSpawn--, 0),
            girth,
            girth,
            1,
            WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level,
            leaf,
            startPos.offset(0, leafSpawn--, 0),
            girth,
            0.2f * adjustedGirth + girth,
            1,
            WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level,
            leaf,
            startPos.offset(0, leafSpawn, 0),
            girth,
            0.2f * adjustedGirth + girth,
            1,
            WorldGenHelper.EnumReplaceMode.SOFT
        );

        for (BlockPos branchEnd : branchEnds) {
            WorldGenHelper.generateCylinderFromPos(
                level,
                leaf,
                branchEnd,
                2.0f + girth,
                2,
                WorldGenHelper.EnumReplaceMode.AIR
            );
        }
    }
}
