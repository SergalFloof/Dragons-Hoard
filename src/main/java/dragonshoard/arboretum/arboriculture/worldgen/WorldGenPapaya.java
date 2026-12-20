
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenPapaya extends WorldGenTree {

    public WorldGenPapaya(ITreeGenData tree) {
        super(tree, 7, 2);
    }

    @Override
    public Set<BlockPos> generateTrunk(Level level, RandomSource random, TreeBlockTypeLog wood, BlockPos startPos) {
        WorldGenHelper.generateTreeTrunk(
            level, random, wood, startPos, height, girth, 0, 0, null, 0
        );

        return WorldGenHelper.generateBranches(
            level,
            random,
            wood,
            startPos.offset(0, height - 1, 0),
            girth,
            0.15f,
            0.25f,
            height / 4,
            1,
            0.25f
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
                1 + girth,
                1,
                WorldGenHelper.EnumReplaceMode.AIR
            );
        }

        int yCenter = height - girth;
        yCenter = yCenter > 3 ? yCenter : 4;

        int radius = Math.round(
            (2 + random.nextInt(girth)) * (height / 8.0f)
        );

        WorldGenHelper.generateSphere(
            level,
            startPos.offset(0, yCenter, 0),
            radius,
            leaf,
            WorldGenHelper.EnumReplaceMode.AIR
        );
    }
}
