
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenBaobab extends WorldGenTree {

    public WorldGenBaobab(ITreeGenData tree) {
        super(tree, 6, 6);
    }

    @Override
    public Set<BlockPos> generateTrunk(
            Level level,
            RandomSource random,
            TreeBlockTypeLog wood,
            BlockPos startPos) {

        WorldGenHelper.generateTreeTrunk(
                level,
                random,
                wood,
                startPos,
                height - 1,
                girth,
                0,
                0,
                null,
                0
        );

        if (random.nextFloat() < 0.3f) {
            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level,
                    wood,
                    startPos.offset(0, height - 1, 0),
                    girth,
                    girth,
                    1,
                    WorldGenHelper.EnumReplaceMode.SOFT
            );
        } else if (random.nextBoolean()) {
            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level,
                    wood,
                    startPos.offset(0, height - 1, girth / 2),
                    girth,
                    girth - 1,
                    1,
                    WorldGenHelper.EnumReplaceMode.SOFT
            );
        }

        return WorldGenHelper.generateBranches(
                level,
                random,
                wood,
                startPos.offset(0, height - 2, 0),
                girth,
                0,
                0.5f,
                4,
                6,
                1.0f
        );
    }

    @Override
    protected void generateLeaves(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            List<BlockPos> branchEnds,
            BlockPos startPos) {

        for (BlockPos branchEnd : branchEnds) {
            WorldGenHelper.generateCylinderFromPos(
                    level,
                    leaf,
                    branchEnd,
                    girth,
                    2,
                    WorldGenHelper.EnumReplaceMode.AIR
            );
        }

        int leafSpawn = height + 1;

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
                startPos.offset(0, leafSpawn--, 0),
                girth,
                1.5f + girth,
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

        // Add tree top.
        for (int times = 0; times < height / 2; times++) {
            int h = height - 1 + random.nextInt(4);

            if (random.nextBoolean() && h < height / 2) {
                h = height / 2 + random.nextInt(height / 2);
            }

            int xOffset = -girth + random.nextInt(2 * girth);
            int zOffset = -girth + random.nextInt(2 * girth);

            BlockPos center = startPos.offset(xOffset, h, zOffset);

            int radius = 1;

            if (girth > 1) {
                radius += random.nextInt(girth - 1);
            }

            WorldGenHelper.generateSphere(
                    level,
                    center,
                    radius,
                    leaf,
                    WorldGenHelper.EnumReplaceMode.AIR
            );
        }

        // Add smaller twigs below for flavour.
        for (int times = 0; times < height / 4; times++) {
            int delim = modifyByHeight(level, 6, 0, height);
            int h = delim + (delim < height
                    ? random.nextInt(height - delim)
                    : 0);

            if (random.nextBoolean() && h < height / 2) {
                h = height / 2 + random.nextInt(height / 2);
            }

            int xOffset = -1 + random.nextInt(3);
            int zOffset = -1 + random.nextInt(3);

            BlockPos center = startPos.offset(xOffset, h, zOffset);

            int radius = 1 + random.nextInt(2);

            WorldGenHelper.generateSphere(
                    level,
                    center,
                    radius,
                    leaf,
                    WorldGenHelper.EnumReplaceMode.AIR
            );
        }
    }
}
