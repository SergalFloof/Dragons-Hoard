
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.List;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper.EnumReplaceMode;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenBanana extends WorldGenExtendedTree {

    public WorldGenBanana(ITreeGenData tree) {
        super(tree, 6, 1);
    }

    @Override
    protected void generateLeaves(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            List<BlockPos> branchEnds,
            BlockPos startPos
    ) {
        int leafSpawn = this.height + 1;

        generateLayer(level, random, leaf, startPos, leafSpawn--, this.girth);
        generateLayer(level, random, leaf, startPos, leafSpawn--, this.girth + 1.5F);
        generateLayer(level, random, leaf, startPos, leafSpawn, this.girth + 1.0F);
    }

    private void generateLayer(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            BlockPos startPos,
            int layerHeight,
            float radius
    ) {
        WorldGenUtils.generateCylinderFromTreeStartPos(
                level,
                random,
                leaf,
                startPos.above(layerHeight),
                this.girth,
                radius,
                1,
                0.0F,
                EnumReplaceMode.AIR
        );
    }
}
