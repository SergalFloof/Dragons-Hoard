
package dragonshoard.binnie.extratrees.gen;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenHolly {

    public static class Holly extends BinnieWorldGenTree {

        public Holly(ITreeGenData tree) {
            super(tree, 4, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 1;
            final float bottom = 1.0F;

            float width = this.height * randBetween(0.4F, 0.45F, random);
            if (width < 1.5F) {
                width = 1.5F;
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, 0.4F * width);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, 0.8F * width);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width);
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn, this.girth, 1.0F);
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
