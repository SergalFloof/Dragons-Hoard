
package dragonshoard.binnie.extratrees.gen;

import java.util.List;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.core.worldgen.WorldGenHelper.EnumReplaceMode;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenBeech {

    public static class CommonBeech extends BinnieWorldGenTree {

        public CommonBeech(ITreeGenData tree) {
            super(tree, 5, 3);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos
        ) {
            float leafSpawn = this.height + 1;
            float bottom = WorldGenUtils.randBetween(random, 2, 3);

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth + 1.5F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth + 2.5F);
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth + 1.85F);
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn, this.girth + 1.5F);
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

    public static class CopperBeech extends CommonBeech {

        public CopperBeech(ITreeGenData tree) {
            super(tree);
        }
    }
}
