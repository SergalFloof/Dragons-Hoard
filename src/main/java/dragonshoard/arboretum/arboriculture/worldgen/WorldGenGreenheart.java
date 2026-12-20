
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenGreenheart extends WorldGenTree {

    public WorldGenGreenheart(ITreeGenData tree) {
        super(tree, 10, 8);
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
                height,
                girth,
                0,
                0.4f,
                null,
                0
        );

        WorldGenHelper.generateSupportStems(
                wood,
                level,
                random,
                startPos,
                height,
                girth,
                0.5f,
                0.2f
        );

        return Collections.emptySet();
    }

    @Override
    protected void generateLeaves(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            List<BlockPos> branchEnds,
            BlockPos startPos) {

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
                0.5f + girth,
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

        while (leafSpawn > height - 4) {
            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level,
                    leaf,
                    startPos.offset(0, leafSpawn--, 0),
                    girth,
                    1.9f + girth,
                    1,
                    WorldGenHelper.EnumReplaceMode.SOFT
            );
        }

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
                0.5f + girth,
                1,
                WorldGenHelper.EnumReplaceMode.SOFT
        );

        if (height > 10) {
            // Add some smaller twigs below for flavour.
            for (int times = 0; times < height / 4; times++) {
                int h = 10 + random.nextInt(height - 10);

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
}
