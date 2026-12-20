
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenCherry extends WorldGenTree {

    public WorldGenCherry(ITreeGenData tree) {
        super(tree, 4, 4);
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
                0,
                null,
                0
        );

        Set<BlockPos> branchCoords = new HashSet<>();

        int branchHeight = height - 1;
        int branchWidth = height / 2;

        while (branchHeight > 2) {
            branchCoords.addAll(WorldGenHelper.generateBranches(
                    level,
                    random,
                    wood,
                    startPos.offset(0, branchHeight, 0),
                    girth,
                    0.2f,
                    0.5f,
                    branchWidth,
                    1,
                    1.0f
            ));

            branchHeight -= 2;
            branchWidth++;
        }

        return branchCoords;
    }

    @Override
    protected void generateLeaves(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            List<BlockPos> branchEnds,
            BlockPos startPos) {

        int leafSpawn = height + 2;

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
                startPos.offset(0, leafSpawn, 0),
                girth,
                1 + girth,
                1,
                WorldGenHelper.EnumReplaceMode.SOFT
        );

        for (BlockPos branchEnd : branchEnds) {
            WorldGenHelper.generateCircle(
                    level,
                    random,
                    branchEnd.above(),
                    3,
                    3,
                    1,
                    leaf,
                    1.0f,
                    WorldGenHelper.EnumReplaceMode.AIR
            );

            WorldGenHelper.generateCircle(
                    level,
                    random,
                    branchEnd,
                    4,
                    3,
                    1,
                    leaf,
                    1.0f,
                    WorldGenHelper.EnumReplaceMode.AIR
            );
        }
    }
}
