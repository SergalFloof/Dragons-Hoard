
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenKapok extends WorldGenTree {

    public WorldGenKapok(ITreeGenData tree) {
        super(tree, 10, 8);
    }

    @Override
    public Set<BlockPos> generateTrunk(Level level, RandomSource random, TreeBlockTypeLog wood, BlockPos startPos) {
        WorldGenHelper.generateTreeTrunk(
            level, random, wood, startPos, height, girth, 0, 0.6f, null, 0
        );

        WorldGenHelper.generateSupportStems(
            wood, level, random, startPos, height, girth, 0.8f, 0.4f
        );

        Set<BlockPos> branchCoords = new HashSet<>();
        int leafSpawn = height + 1;

        while (leafSpawn > height - 4) {
            int radius = Math.round(girth * (height - leafSpawn) / 1.5f) + 6;

            branchCoords.addAll(WorldGenHelper.generateBranches(
                level,
                random,
                wood,
                startPos.offset(0, leafSpawn, 0),
                girth,
                0.3f,
                0.25f,
                radius,
                6,
                1.0f
            ));

            leafSpawn -= 2;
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

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 0.5f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn, 0),
            girth, 1.9f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        for (BlockPos branchEnd : branchEnds) {
            WorldGenHelper.generateCylinderFromPos(
                level,
                leaf,
                branchEnd.above(),
                2.0f + girth,
                2,
                WorldGenHelper.EnumReplaceMode.AIR
            );
        }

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
