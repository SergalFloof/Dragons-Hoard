
package dragonshoard.forestry.arboriculture.worldgen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;

public class WorldGenSpruce extends WorldGenTree {

    public WorldGenSpruce(ITreeGenData tree) {
        super(tree, 5, 3);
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

        int branchSpawn = height - 1;
        int branchWidth = height / 4;

        while (branchSpawn > 2) {
            branchEnds.addAll(WorldGenHelper.generateBranches(
                level,
                random,
                wood,
                startPos.offset(0, branchSpawn, 0),
                girth,
                0.2f,
                0.5f,
                branchWidth,
                1,
                1.0f
            ));

            branchSpawn -= 2;
            branchWidth++;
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
            1.0f + girth,
            1,
            WorldGenHelper.EnumReplaceMode.SOFT
        );

        int leafRadius = 4;

        for (BlockPos branchEnd : branchEnds) {
            WorldGenHelper.generateCircle(
                level,
                random,
                branchEnd,
                leafRadius,
                3,
                2,
                leaf,
                1.0f,
                WorldGenHelper.EnumReplaceMode.SOFT
            );
        }

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level,
            leaf,
            startPos.offset(0, leafSpawn--, 0),
            girth,
            2.0f + girth,
            1,
            WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level,
            leaf,
            startPos.offset(0, leafSpawn, 0),
            girth,
            1.0f + girth,
            1,
            WorldGenHelper.EnumReplaceMode.SOFT
        );
    }
}
