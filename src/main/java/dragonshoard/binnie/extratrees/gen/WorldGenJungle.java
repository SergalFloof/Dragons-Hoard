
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

public class WorldGenJungle {

    public static class Brazilwood extends WorldGenExtraTree {

        public Brazilwood(ITreeGenData tree) {
            super(tree, 4, 2);
        }

        @Override
        protected void generateLeaves(Level level, RandomSource random,
                TreeBlockTypeLeaf leaf, List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height;
            final float bottom = 1.0F;

            float width = this.height * randBetween(0.15F, 0.2F, random);
            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 0.8F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width);
            }
        }
    }

    public static class Logwood extends WorldGenExtraTree {

        public Logwood(ITreeGenData tree) {
            super(tree, 4, 2);
        }

        @Override
        protected void generateLeaves(Level level, RandomSource random,
                TreeBlockTypeLeaf leaf, List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height;
            final float bottom = randBetween(1.0F, 2.0F, random);

            float width = this.height * randBetween(0.25F, 0.3F, random);
            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 1.0F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width);

                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width - 0.7F);
            }
        }
    }

    public static class Rosewood extends WorldGenExtraTree {

        public Rosewood(ITreeGenData tree) {
            super(tree, 6, 2);
        }

        @Override
        protected void generateLeaves(Level level, RandomSource random,
                TreeBlockTypeLeaf leaf, List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height + 1;
            final float bottom = randBetween(1.0F, 2.0F, random);

            float width = this.height * randBetween(0.2F, 0.25F, random);
            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 1.0F);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 0.5F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width);

                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width - 0.7F);
            }
        }
    }

    public static class Purpleheart extends WorldGenExtraTree {

        public Purpleheart(ITreeGenData tree) {
            super(tree, 7, 2);
        }

        @Override
        protected void generateLeaves(Level level, RandomSource random,
                TreeBlockTypeLeaf leaf, List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height + 1;

            float width = this.height * randBetween(0.2F, 0.25F, random);
            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 1.0F);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 0.5F);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn, width - 0.7F);
        }
    }

    public static class OsangeOrange extends WorldGenExtraTree {

        public OsangeOrange(ITreeGenData tree) {
            super(tree, 5, 1);
        }

        @Override
        protected void generateLeaves(Level level, RandomSource random,
                TreeBlockTypeLeaf leaf, List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height;
            final float bottom = randBetween(1.0F, 2.0F, random);

            float width = this.height * randBetween(0.2F, 0.25F, random);
            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 1.0F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width - 0.6F);
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn, width);
        }
    }

    public static class OldFustic extends WorldGenExtraTree {

        public OldFustic(ITreeGenData tree) {
            super(tree, 5, 2);
        }

        @Override
        protected void generateLeaves(Level level, RandomSource random,
                TreeBlockTypeLeaf leaf, List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height;
            final float bottom = randBetween(1.0F, 2.0F, random);

            float width = this.height * randBetween(0.25F, 0.3F, random);
            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 0.7F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width);

                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width - 0.5F);
            }
        }
    }

    public static class Coffee extends WorldGenExtraTree {

        public Coffee(ITreeGenData tree) {
            super(tree, 3, 1);
        }

        @Override
        protected void generateLeaves(Level level, RandomSource random,
                TreeBlockTypeLeaf leaf, List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height;
            final float bottom = 1.0F;

            float width = this.height * randBetween(0.25F, 0.3F, random);
            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 0.5F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width);
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn, width - 0.3F);
        }
    }

    public static class BrazilNut extends WorldGenExtraTree {

        public BrazilNut(ITreeGenData tree) {
            super(tree, 7, 1);
        }

        @Override
        protected void generateLeaves(Level level, RandomSource random,
                TreeBlockTypeLeaf leaf, List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height + 1;
            final float bottom = this.height - 3;

            float width = this.height * randBetween(0.25F, 0.3F, random);
            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 1.0F);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 0.5F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width);
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn, width - 0.5F);
        }
    }

    public static class Shrub15 extends WorldGenExtraTree {

        public Shrub15(ITreeGenData tree) {
            super(tree, 4, 1);
        }

        @Override
        protected void generateLeaves(Level level, RandomSource random,
                TreeBlockTypeLeaf leaf, List<BlockPos> branchEnds, BlockPos startPos) {

            float leafSpawn = this.height;
            final float bottom = 1.0F;

            float width = this.height * randBetween(0.15F, 0.2F, random);
            if (width < 1.5F) {
                width = 1.5F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 0.8F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width);
            }
        }
    }

    private static void generateLayer(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            BlockPos startPos,
            int girth,
            int layerHeight,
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
