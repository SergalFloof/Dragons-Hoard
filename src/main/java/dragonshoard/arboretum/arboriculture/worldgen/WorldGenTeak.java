
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenTeak extends WorldGenTree {

    public WorldGenTeak(ITreeGenData tree) {
        super(tree, 6, 3);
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

        int branchWidth = height / 3;

        return WorldGenHelper.generateBranches(
            level,
            random,
            wood,
            startPos.offset(0, height - 3, 0),
            girth,
            0.2f,
            0.5f,
            branchWidth,
            1,
            1.0f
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
        float leafMultiplier = height / 6.0f;
        if (leafMultiplier > 2) {
            leafMultiplier = 2;
        }

        for (BlockPos branchEnd : branchEnds) {
            WorldGenHelper.generateCircle(
                level,
                random,
                branchEnd,
                2,
                Math.round(3 * leafMultiplier),
                2,
                leaf,
                1.0f,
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
            girth, 0.5f * leafMultiplier + girth,
            1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 1.9f * leafMultiplier + girth,
            1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 1.9f * leafMultiplier + girth,
            1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        if (random.nextBoolean()) {
            WorldGenHelper.generateCylinderFromTreeStartPos(
                level, leaf, startPos.offset(0, leafSpawn--, 0),
                girth, 1.9f * leafMultiplier + girth,
                1, WorldGenHelper.EnumReplaceMode.SOFT
            );
        }

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn, 0),
            girth, 0.5f * leafMultiplier + girth,
            1, WorldGenHelper.EnumReplaceMode.SOFT
        );
    }
}
