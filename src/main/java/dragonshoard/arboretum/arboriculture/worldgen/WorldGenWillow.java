
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenWillow extends WorldGenTree {

    public WorldGenWillow(ITreeGenData tree) {
        super(tree, 5, 2);
    }

    @Override
    public Set<BlockPos> generateTrunk(
        Level level,
        RandomSource random,
        TreeBlockTypeLog wood,
        BlockPos startPos
    ) {
        WorldGenHelper.generateTreeTrunk(
            level, random, wood, startPos, height, girth, 0, 0.8f, null, 0
        );

        WorldGenHelper.generateSupportStems(
            wood, level, random, startPos, height, girth, 0.2f, 0.2f
        );

        int leafSpawn = height - 4;

        while (leafSpawn > 2) {
            // Support branches for tall willows keep the leaves from decaying immediately.
            if ((leafSpawn - 3) % 6 == 0) {
                WorldGenHelper.generateBranches(
                    level,
                    random,
                    wood,
                    startPos.offset(0, leafSpawn, 0),
                    girth,
                    0,
                    0,
                    2,
                    1,
                    1.0f
                );
            }

            leafSpawn--;
        }

        return Collections.emptySet();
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
            girth, 1.5f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 2.5f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 3.0f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 3.0f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        while (leafSpawn > 2) {
            WorldGenHelper.generateCircleFromTreeStartPos(
                level,
                random,
                startPos.offset(0, leafSpawn--, 0),
                girth,
                4.0f,
                2,
                1,
                leaf,
                1.0f,
                WorldGenHelper.EnumReplaceMode.AIR
            );
        }

        WorldGenHelper.generateCircleFromTreeStartPos(
            level, random, startPos.offset(0, leafSpawn--, 0),
            girth, 4.0f, 1, 1, leaf, 1.0f,
            WorldGenHelper.EnumReplaceMode.AIR
        );

        WorldGenHelper.generateCircleFromTreeStartPos(
            level, random, startPos.offset(0, leafSpawn--, 0),
            girth, 4.0f, 1, 1, leaf, 1.0f,
            WorldGenHelper.EnumReplaceMode.AIR
        );

        WorldGenHelper.generateCircleFromTreeStartPos(
            level, random, startPos.offset(0, leafSpawn, 0),
            girth, 4.0f, 1, 1, leaf, 0.4f,
            WorldGenHelper.EnumReplaceMode.AIR
        );
    }
}
