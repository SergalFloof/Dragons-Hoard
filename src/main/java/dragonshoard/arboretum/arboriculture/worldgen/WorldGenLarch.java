
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.List;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenLarch extends WorldGenTree {

    public WorldGenLarch(ITreeGenData tree) {
        super(tree, 6, 5);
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

        float sizeMultiplier = Math.max(height / 8, 1.0f);

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, sizeMultiplier + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        while (leafSpawn > 2) {
            WorldGenHelper.generateCylinderFromTreeStartPos(
                level, leaf, startPos.offset(0, leafSpawn--, 0),
                girth, 2 * sizeMultiplier + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
            );

            WorldGenHelper.generateCylinderFromTreeStartPos(
                level, leaf, startPos.offset(0, leafSpawn--, 0),
                girth, sizeMultiplier + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
            );
        }
    }
}
