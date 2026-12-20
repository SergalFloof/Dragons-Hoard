
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenChestnut extends WorldGenTree {

    public WorldGenChestnut(ITreeGenData tree) {
        super(tree, 7, 3);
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

        int branchHeight = 4;

        if (random.nextBoolean()) {
            branchHeight--;
        }

        int branchRadius = height / 2;

        return WorldGenHelper.generateBranches(
                level,
                random,
                wood,
                startPos.offset(0, branchHeight, 0),
                girth,
                0.5f,
                0.5f,
                branchRadius,
                2,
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

        while (leafSpawn > 4) {
            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level,
                    leaf,
                    startPos.offset(0, leafSpawn--, 0),
                    girth,
                    2.0f + girth,
                    1,
                    WorldGenHelper.EnumReplaceMode.SOFT
            );
        }

        if (random.nextBoolean()) {
            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level,
                    leaf,
                    startPos.offset(0, leafSpawn--, 0),
                    girth,
                    2.0f + girth,
                    1,
                    WorldGenHelper.EnumReplaceMode.SOFT
            );
        }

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

        WorldGenHelper.generateCylinderFromTreeStartPos(
                level,
                leaf,
                startPos.offset(0, leafSpawn, 0),
                girth,
                1.5f + girth,
                1,
                WorldGenHelper.EnumReplaceMode.SOFT
        );
    }
}
