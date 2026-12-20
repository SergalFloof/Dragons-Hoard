
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenMahoe extends WorldGenTree {

    public WorldGenMahoe(ITreeGenData tree) {
        super(tree, 6, 3);
    }

    @Override
    public Set<BlockPos> generateTrunk(Level level, RandomSource random, TreeBlockTypeLog wood, BlockPos startPos) {
        Set<BlockPos> branchCoords = new HashSet<>();

        branchCoords.addAll(WorldGenHelper.generateTreeTrunk(
            level,
            random,
            wood,
            startPos,
            height,
            girth,
            0,
            0,
            null,
            0
        ));

        for (int yBranch = 2; yBranch < height - 1; yBranch++) {
            branchCoords.addAll(WorldGenHelper.generateBranches(
                level,
                random,
                wood,
                startPos.offset(0, yBranch, 0),
                girth,
                0.15f,
                0.25f,
                Math.round((height - yBranch) * 0.75f),
                1,
                0.25f
            ));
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
        for (BlockPos branchEnd : branchEnds) {
            WorldGenHelper.generateCylinderFromPos(
                level,
                leaf,
                branchEnd,
                2 + girth,
                2,
                WorldGenHelper.EnumReplaceMode.AIR
            );
        }

        int yCenter = height - girth;
        yCenter = yCenter > 3 ? yCenter : 4;

        WorldGenHelper.generateSphere(
            level,
            startPos.offset(0, yCenter, 0),
            3 + random.nextInt(girth),
            leaf,
            WorldGenHelper.EnumReplaceMode.AIR
        );
    }
}
