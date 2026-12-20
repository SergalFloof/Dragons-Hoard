
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.List;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenLemon extends WorldGenTree {

    public WorldGenLemon(ITreeGenData tree) {
        super(tree, 6, 3);
    }

    @Override
    protected void generateLeaves(
        Level level,
        RandomSource random,
        TreeBlockTypeLeaf leaf,
        List<BlockPos> branchEnds,
        BlockPos startPos
    ) {
        int yCenter = height - girth;
        yCenter = yCenter > 2 ? yCenter : 3;

        int radius = Math.round((2 + random.nextInt(girth)) * (height / 4.0f));

        if (radius > 4) {
            radius = 4;
        }

        WorldGenHelper.generateSphere(
            level,
            startPos.offset(0, yCenter, 0),
            radius,
            leaf,
            WorldGenHelper.EnumReplaceMode.AIR
        );
    }
}
