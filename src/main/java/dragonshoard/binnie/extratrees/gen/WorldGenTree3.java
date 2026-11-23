
package dragonshoard.binnie.extratrees.gen;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenTree3 {

    public static class Hazel extends BinnieWorldGenTree {

        public Hazel(ITreeGenData tree) {
            super(tree, 5, 1);
        }

        @Override
        protected void generateLeaves(
                Level level, RandomSource random, TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height + 1;
            final float bottom = 3.0F;
            float width = this.height * randBetween(0.45F, 0.5F, random);

            if (width < 2.5F) {
                width = 2.5F;
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width - 1.0F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width);
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width - 0.3F);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width - 0.6F);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn, this.girth, width - 1.2F);
        }
    }

    public static class Sycamore extends BinnieWorldGenTree {

        public Sycamore(ITreeGenData tree) {
            super(tree, 6, 2);
        }

        @Override
        protected void generateLeaves(
                Level level, RandomSource random, TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height;
            final float bottom = randBetween(2.0F, 3.0F, random);
            float width = this.height * randBetween(0.35F, 0.4F, random);

            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width - 1.3F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width - 0.6F);
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width);
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn, this.girth, width - 0.8F);
        }
    }

    public static class Hawthorn extends BinnieWorldGenTree {

        public Hawthorn(ITreeGenData tree) {
            super(tree, 4, 1);
        }

        @Override
        protected void generateLeaves(
                Level level, RandomSource random, TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height + 1;
            final float bottom = randBetween(1.0F, 2.0F, random);
            float width = this.height * randBetween(0.4F, 0.45F, random);

            if (width < 1.5F) {
                width = 1.5F;
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, 0.8F * width);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width);
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width - 0.5F);
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn, this.girth, 0.7F * width);
        }
    }

    public static class Pecan extends BinnieWorldGenTree {

        public Pecan(ITreeGenData tree) {
            super(tree, 6, 2);
        }

        @Override
        protected void generateLeaves(
                Level level, RandomSource random, TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height + 1;
            final float bottom = 2.0F;
            float width = this.height * randBetween(0.6F, 0.65F, random);

            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, 0.3F * width);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, 0.6F * width);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, 0.8F * width);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, 0.9F * width);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width);
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn, this.girth, 0.6F * width);
        }
    }

    public static class Elm extends BinnieWorldGenTree {

        public Elm(ITreeGenData tree) {
            super(tree, 6, 2);
        }

        @Override
        protected void generateLeaves(
                Level level, RandomSource random, TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height + 1;
            final float bottom = randBetween(2.0F, 3.0F, random);
            float width = this.height * randBetween(0.45F, 0.5F, random);

            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width - 1.0F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width - 0.5F);
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width);
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn, this.girth, width - 0.5F);
        }
    }

    public static class Elder extends BinnieWorldGenTree {

        public Elder(ITreeGenData tree) {
            super(tree, 4, 1);
        }

        @Override
        protected void generateLeaves(
                Level level, RandomSource random, TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height + 1;
            final float bottom = 3.0F;
            float width = this.height * randBetween(0.55F, 0.6F, random);

            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width - 1.0F);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width - 0.4F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width);
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width - 0.4F);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn, this.girth, width - 1.0F);
        }
    }

    public static class Hornbeam extends BinnieWorldGenTree {

        public Hornbeam(ITreeGenData tree) {
            super(tree, 5, 2);
        }

        @Override
        protected void generateLeaves(
                Level level, RandomSource random, TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height + 1;
            final float bottom = 2.0F;
            float width = this.height * randBetween(0.55F, 0.6F, random);

            if (width < 1.5F) {
                width = 1.5F;
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, 0.3F * width);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, 0.7F * width);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width);
            }
        }
    }

    public static class Sallow extends BinnieWorldGenTree {

        public Sallow(ITreeGenData tree) {
            super(tree, 4, 1);
        }

        @Override
        protected void generateLeaves(
                Level level, RandomSource random, TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height + 1;
            final float bottom = 2.0F;
            float width = this.height * randBetween(0.6F, 0.65F, random);

            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, 0.3F * width);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, 0.6F * width);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, 0.8F * width);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, 0.9F * width);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width);
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn, this.girth, 0.6F * width);
        }
    }

    public static class AcornOak extends BinnieWorldGenTree {

        public AcornOak(ITreeGenData tree) {
            super(tree, 6, 2);
        }

        @Override
        protected void generateLeaves(
                Level level, RandomSource random, TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height + 1;
            final float bottom = 3.0F;
            float width = this.height * randBetween(0.45F, 0.5F, random);

            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width * 0.4F);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width * 0.7F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width - 0.2F);
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth, width);
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn, this.girth, width - 0.5F);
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
