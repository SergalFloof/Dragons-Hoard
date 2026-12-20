
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.List;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenDate extends WorldGenTree {

    public WorldGenDate(ITreeGenData tree) {
        super(tree, 6, 2);
    }

    @Override
    protected void generateLeaves(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            List<BlockPos> branchEnds,
            BlockPos startPos) {

        int leafSpawn = height + 1;
        float radiusMultiplier = height / 6.0f;

        WorldGenHelper.generateCylinderFromTreeStartPos(
                level,
                leaf,
                startPos.offset(0, leafSpawn--, 0),
                girth,
                radiusMultiplier * 2.0f + girth,
                1,
                WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
                level,
                leaf,
                startPos.offset(0, leafSpawn--, 0),
                girth,
                radiusMultiplier * 0.5f + girth,
                1,
                WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
                level,
                leaf,
                startPos.offset(0, leafSpawn, 0),
                girth,
                girth,
                1,
                WorldGenHelper.EnumReplaceMode.SOFT
        );
    }
}
