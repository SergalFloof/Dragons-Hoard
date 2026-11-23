
package dragonshoard.binnie.extratrees.gen;

import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenPrune extends BinnieWorldGenTree {

    public WorldGenPrune(final ITree tree) {
        super(tree, 6, 2);
    }

    @Override
    protected void generateLeaves(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            List<BlockPos> branchEnds,
            BlockPos startPos) {

        int leafSpawn = this.height;

        final float width = this.height / randBetween(1.7F, 2.1F, random);
        final int bottom = randBetween(2, 3, random);

        generateLayer(level, random, leaf, startPos,
                leafSpawn--, this.girth, 0.4F * width);

        generateLayer(level, random, leaf, startPos,
                leafSpawn--, this.girth, 0.7F * width);

        while (leafSpawn > bottom) {
            generateLayer(level, random, leaf, startPos,
                    leafSpawn--, this.girth, width);
        }

        generateLayer(level, random, leaf, startPos,
                leafSpawn--, this.girth, 0.6F * width);

        generateLayer(level, random, leaf, startPos,
                leafSpawn, this.girth, 0.3F * width);
    }

    private void generateLayer(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            BlockPos startPos,
            int layerHeight,
            int girth,
            float radius) {

        WorldGenUtils.generateCylinderFromTreeStartPos(
                level,
                random,
                leaf,
                startPos.above(layerHeight),
                girth,
                radius,
                1,
                0.0F,
                WorldGenHelper.EnumReplaceMode.AIR
        );
    }
}
