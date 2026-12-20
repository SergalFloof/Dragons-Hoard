
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenSilverLime extends WorldGenTree {

    public WorldGenSilverLime(ITreeGenData tree) {
        super(tree, 6, 4);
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

        BlockPos pos = startPos.offset(0, 3 + random.nextInt(1), 0);

        return WorldGenHelper.generateBranches(
            level,
            random,
            wood,
            pos,
            girth,
            0.25f,
            0.10f,
            Math.round(height * 0.25f),
            2,
            0.5f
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
                girth,
                1,
                WorldGenHelper.EnumReplaceMode.AIR
            );
        }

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

        float radius = 1;

        while (leafSpawn > 1) {
            WorldGenHelper.generateCylinderFromTreeStartPos(
                level,
                leaf,
                startPos.offset(0, leafSpawn--, 0),
                girth,
                radius + girth,
                1,
                WorldGenHelper.EnumReplaceMode.SOFT
            );

            radius += 0.25f;
        }
    }
}
