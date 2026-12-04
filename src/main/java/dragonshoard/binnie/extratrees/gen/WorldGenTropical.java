
package dragonshoard.binnie.extratrees.gen;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenExtraTree;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenUtils;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenTropical {

    public static class Mango extends WorldGenExtraTree {

        public Mango(ITreeGenData tree) {
            super(tree, 5, 1);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height;
            float width = this.height * randBetween(0.7F, 0.75F, random);
            final float bottom = 2.0F;

            if (width < 1.2F) {
                width = 1.55F;
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width * 0.3F);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width * 0.5F);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width * 0.7F);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width * 0.8F);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width * 0.9F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width);
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn, this.girth, width - 1.0F);
        }
    }

    private static void generateLayer(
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
