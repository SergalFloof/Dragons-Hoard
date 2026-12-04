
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

public class WorldGenPoplar {

    public static class Aspen extends WorldGenExtraTree {

        public Aspen(ITreeGenData tree) {
            super(tree, 5, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height;

            final float bottom = randBetween(
                    this.height / 2,
                    this.height / 2 + 1,
                    random
            ) + 1;

            float width = this.height * randBetween(0.25F, 0.35F, random);

            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, 0.5F * width);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth,
                        randBetween(0.9F, 1.1F, random) * width);
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, 0.8F * width);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn, this.girth, 0.4F * width);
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
}
