
package dragonshoard.forestry.arboriculture.worldgen;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;

public class WorldGenPoplar extends WorldGenTree {

    public WorldGenPoplar(ITreeGenData tree) {
        super(tree, 8, 3);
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
        float leafRadius = (girth - 1.0f) / 2.0f;

        while (leafSpawn > girth - 1) {
            WorldGenHelper.generateCylinderFromTreeStartPos(
                level,
                leaf,
                startPos.offset(0, leafSpawn--, 0),
                girth,
                leafRadius + girth,
                1,
                WorldGenHelper.EnumReplaceMode.SOFT
            );
        }
    }
}
