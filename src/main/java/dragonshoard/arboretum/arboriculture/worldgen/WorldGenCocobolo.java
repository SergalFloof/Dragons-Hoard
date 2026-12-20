
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenCocobolo extends WorldGenTree {

    public WorldGenCocobolo(ITreeGenData tree) {
        super(tree, 8, 8);
    }

    @Override
    public Set<BlockPos> generateTrunk(
            Level level,
            RandomSource random,
            TreeBlockTypeLog wood,
            BlockPos startPos) {

        return WorldGenHelper.generateTreeTrunk(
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
    }

    @Override
    protected void generateLeaves(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            List<BlockPos> branchEnds,
            BlockPos startPos) {

        int leafSpawn = height;

        for (BlockPos treeTop : branchEnds) {
            WorldGenHelper.addBlock(
                    level,
                    treeTop.above(),
                    leaf,
                    WorldGenHelper.EnumReplaceMode.AIR
            );
        }

        leafSpawn--;

        WorldGenHelper.generateCylinderFromTreeStartPos(
                level,
                leaf,
                startPos.offset(0, leafSpawn--, 0),
                girth,
                1.0f + girth,
                1,
                WorldGenHelper.EnumReplaceMode.SOFT
        );

        if (height > 10) {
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

        WorldGenHelper.generateCylinderFromTreeStartPos(
                level,
                leaf,
                startPos.offset(0, leafSpawn, 0),
                girth,
                girth,
                1,
                WorldGenHelper.EnumReplaceMode.SOFT
        );

        leafSpawn--;

        while (leafSpawn > 4) {
            int offset = random.nextBoolean() ? -1 : 1;

            float radius = (leafSpawn % 2 == 0)
                    ? 2.0f + girth
                    : girth;

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level,
                    leaf,
                    startPos.offset(offset, leafSpawn, offset),
                    girth,
                    radius,
                    1,
                    WorldGenHelper.EnumReplaceMode.AIR
            );

            leafSpawn--;
        }
    }
}
