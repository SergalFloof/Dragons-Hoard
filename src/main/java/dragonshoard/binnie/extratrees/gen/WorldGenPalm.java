
package dragonshoard.binnie.extratrees.gen;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenPalm {

    public static class Coconut extends BinnieWorldGenTree {

        public Coconut(ITreeGenData tree) {
            super(tree, 6, 1);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 1;

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, this.girth - 1.0F);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, this.girth + 0.5F);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn, this.girth, this.girth - 0.6F);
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
