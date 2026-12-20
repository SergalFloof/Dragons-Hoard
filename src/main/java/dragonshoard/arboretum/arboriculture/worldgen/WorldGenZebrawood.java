
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenZebrawood extends WorldGenTree {

    public WorldGenZebrawood(ITreeGenData tree) {
        super(tree, 8, 8);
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
            wood, level, random, startPos, height, girth, 0.8f, 0.3f
        );

        return WorldGenHelper.generateBranches(
            level,
            random,
            wood,
            startPos.offset(0, height - 4, 0),
            girth,
            0,
            0.25f,
            3,
            2,
            0.75f
        );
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
            girth, 0.5f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 1.9f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        while (leafSpawn > height - 4) {
            WorldGenHelper.generateCylinderFromTreeStartPos(
                level, leaf, startPos.offset(0, leafSpawn--, 0),
                girth, 2.5f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
            );
        }

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn, 0),
            girth, 1.9f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        // Add some smaller twigs below for flavour.
        for (int times = 0; times < height / 4; times++) {
            int h = 10 + random.nextInt(Math.max(1, height - 10));

            if (random.nextBoolean() && h < height / 2) {
                h = height / 2 + random.nextInt(height / 2);
            }

            int xOffset = -1 + random.nextInt(3);
            int zOffset = -1 + random.nextInt(3);

            WorldGenHelper.generateSphere(
                level,
                startPos.offset(xOffset, h, zOffset),
                1 + random.nextInt(1),
                leaf,
                WorldGenHelper.EnumReplaceMode.AIR
            );
        }
    }
}
