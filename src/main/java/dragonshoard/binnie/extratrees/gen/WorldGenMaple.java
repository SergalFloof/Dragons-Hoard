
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

public class WorldGenMaple {

    public static class RedMaple extends WorldGenExtraTree {

        public RedMaple(ITreeGenData tree) {
            super(tree, 5, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 2;

            final float bottom = randBetween(1.0F, 2.0F, random);
            final float bottom2 = (this.height + bottom) / 2.0F;

            float width = 2.0F;

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, 0.4F * width);

            while (leafSpawn > bottom2) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width);

                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width - 0.4F);
            }

            width += 0.6F;

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width);

                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width - 0.4F);
            }

            if (leafSpawn == bottom) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn, this.girth, width - 0.6F);
            }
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
