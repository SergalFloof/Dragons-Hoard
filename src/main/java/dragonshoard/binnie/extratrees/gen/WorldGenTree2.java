
package dragonshoard.binnie.extratrees.gen;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenTree2 {

    public static class Olive extends BinnieWorldGenTree {

        public Olive(ITreeGenData tree) {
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

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width - 1.0F);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn, this.girth, width - 0.5F);
        }
    }

    public static class Sweetgum extends BinnieWorldGenTree {

        public Sweetgum(ITreeGenData tree) {
            super(tree, 5, 1);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 1;

            final float bottom = randBetween(1.0F, 2.0F, random);
            float width = this.height * randBetween(0.7F, 0.75F, random);

            if (width > 7.0F) {
                width = 7.0F;
            }

            final float coneHeight = leafSpawn - bottom;

            while (leafSpawn > bottom) {
                float radius = 1.0F - (leafSpawn - bottom) / coneHeight;
                radius *= 2.0F - radius;
                radius *= width;

                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, radius);
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn, this.girth, 0.7F * width);
        }
    }

    public static class Locust extends BinnieWorldGenTree {

        public Locust(ITreeGenData tree) {
            super(tree, 6, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 1;

            final float bottom = 2.0F;
            float width = this.height * randBetween(0.35F, 0.4F, random);

            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width - 1.0F);

            while (leafSpawn > bottom + 1.0F) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width - 0.3F);

                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width - 0.7F);
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn, this.girth, width - 0.4F);
        }
    }

    public static class Pear extends BinnieWorldGenTree {

        public Pear(ITreeGenData tree) {
            super(tree, 3, 1);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height;

            final float bottom = randBetween(1.0F, 2.0F, random);
            float width = this.height * randBetween(0.25F, 0.3F, random);

            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width - 1.0F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width);
            }
        }
    }

    public static class Iroko extends BinnieWorldGenTree {

        public Iroko(ITreeGenData tree) {
            super(tree, 6, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height;
            float width = this.height * randBetween(0.45F, 0.5F, random);

            if (width < 2.5F) {
                width = 2.5F;
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width * 0.25F);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width * 0.5F);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width * 0.7F);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn, this.girth, width - 2.0F);
        }
    }

    public static class Gingko extends BinnieWorldGenTree {

        public Gingko(ITreeGenData tree) {
            super(tree, 6, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 2;

            final float bottom = 2.0F;
            float width = this.height * randBetween(0.55F, 0.6F, random);

            if (width > 7.0F) {
                width = 7.0F;
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width - 2.0F);

            while (leafSpawn > bottom * 2.0F + 1.0F) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width - 1.5F);

                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width - 0.9F);
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width - 0.9F);

                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width);
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn, this.girth, 0.7F * width);
        }
    }

    public static class Box extends BinnieWorldGenTree {

        public Box(ITreeGenData tree) {
            super(tree, 3, 1);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height;

            final float bottom = 0.0F;
            final float width = 1.5F;

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width);
            }
        }
    }

    public static class Clove extends BinnieWorldGenTree {

        public Clove(ITreeGenData tree) {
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

            final float bottom = 2.0F;
            float width = this.height * randBetween(0.25F, 0.3F, random);

            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width - 1.0F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width - 0.6F);
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, width);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn, this.girth, width - 0.4F);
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
