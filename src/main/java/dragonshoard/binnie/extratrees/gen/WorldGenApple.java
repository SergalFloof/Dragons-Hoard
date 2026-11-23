
package dragonshoard.binnie.extratrees.gen;

import java.util.List;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.core.worldgen.WorldGenHelper.EnumReplaceMode;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenApple {

    private static final float BUSHINESS = 0.0F;
    private static final EnumReplaceMode REPLACE_MODE = EnumReplaceMode.AIR;

    public static class OrchardApple extends BinnieWorldGenTree {

        public OrchardApple(ITreeGenData tree) {
            super(tree, 3, 6);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos
        ) {
            int leafSpawn = this.height;

            generateLayer(level, random, leaf, startPos, this.girth, leafSpawn--, this.girth + 0.5F);

            while (leafSpawn > 2) {
                generateLayer(level, random, leaf, startPos, this.girth, leafSpawn--, this.girth + 1.5F);
            }

            generateLayer(level, random, leaf, startPos, this.girth, leafSpawn, this.girth + 1.0F);
        }
    }

    public static class SweetCrabapple extends BinnieWorldGenTree {

        public SweetCrabapple(ITreeGenData tree) {
            super(tree, 4, 4);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos
        ) {
            int leafSpawn = this.height;

            generateLayer(level, random, leaf, startPos, this.girth, leafSpawn--, this.girth + 0.5F);
            generateLayer(level, random, leaf, startPos, this.girth, leafSpawn--, this.girth + 1.5F);

            while (leafSpawn > 3) {
                generateLayer(level, random, leaf, startPos, this.girth, leafSpawn--, this.girth + 2.0F);
            }

            generateLayer(level, random, leaf, startPos, this.girth, leafSpawn--, this.girth + 2.5F);
            generateLayer(level, random, leaf, startPos, this.girth, leafSpawn, this.girth + 0.5F);
        }
    }

    public static class FloweringCrabapple extends BinnieWorldGenTree {

        public FloweringCrabapple(ITreeGenData tree) {
            super(tree, 3, 6);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos
        ) {
            int leafSpawn = this.height;

            generateLayer(level, random, leaf, startPos, this.girth, leafSpawn--, this.girth + 0.5F);
            generateLayer(level, random, leaf, startPos, this.girth, leafSpawn--, this.girth + 2.0F);

            while (leafSpawn > 3) {
                generateLayer(level, random, leaf, startPos, this.girth, leafSpawn--, this.girth + 3.0F);
            }

            generateLayer(level, random, leaf, startPos, this.girth, leafSpawn, this.girth + 1.0F);
        }
    }

    public static class PrairieCrabapple extends BinnieWorldGenTree {

        public PrairieCrabapple(ITreeGenData tree) {
            super(tree, 4, 4);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos
        ) {
            int leafSpawn = this.height;

            generateLayer(level, random, leaf, startPos, this.girth, leafSpawn--, this.girth + 0.5F);
            generateLayer(level, random, leaf, startPos, this.girth, leafSpawn--, this.girth + 1.5F);

            while (leafSpawn > 3) {
                generateLayer(level, random, leaf, startPos, this.girth, leafSpawn--, this.girth + 1.85F);
            }

            generateLayer(level, random, leaf, startPos, this.girth, leafSpawn--, this.girth + 1.85F);
            generateLayer(level, random, leaf, startPos, this.girth, leafSpawn, this.girth + 1.5F);
        }
    }

    private static void generateLayer(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            BlockPos startPos,
            int girth,
            int layerHeight,
            float radius
    ) {
        WorldGenUtils.generateCylinderFromTreeStartPos(
                level,
                random,
                leaf,
                startPos.above(layerHeight),
                girth,
                radius,
                1,
                BUSHINESS,
                REPLACE_MODE
        );
    }
}
