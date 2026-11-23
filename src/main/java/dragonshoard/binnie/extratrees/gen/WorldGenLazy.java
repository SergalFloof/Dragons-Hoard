
package dragonshoard.binnie.extratrees.gen;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenLazy {

    public static class Tree extends BinnieWorldGenTree {

        public Tree(ITreeGenData tree) {
            super(tree, 4, 1);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height;

            float width = this.height * randBetween(0.35F, 0.4F, random);
            if (width < 1.2F) {
                width = 1.55F;
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, width - 1.0F);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, width);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn, width - 0.5F);
        }

        private void generateLayer(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                BlockPos startPos,
                int layerHeight,
                float radius) {

            WorldGenUtils.generateCylinderFromTreeStartPos(
                    level,
                    random,
                    leaf,
                    startPos.above(layerHeight),
                    this.girth,
                    radius,
                    1,
                    0.0F,
                    WorldGenHelper.EnumReplaceMode.AIR
            );
        }
    }
}
