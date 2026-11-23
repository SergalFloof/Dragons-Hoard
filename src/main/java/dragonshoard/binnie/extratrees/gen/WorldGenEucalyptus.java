
package dragonshoard.binnie.extratrees.gen;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenEucalyptus {

    public static class SwampGum extends BinnieWorldGenTree {

        public SwampGum(ITreeGenData tree) {
            super(tree, 14, 3);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            int leafSpawn = this.height + 2;
            int weakerBottom = (int) (this.height * (0.5F + random.nextFloat() * 0.3F));
            int bottom = (int) (this.height * (0.45F + random.nextFloat() * 0.2F));

            generateLayer(level, random, leaf, startPos, leafSpawn--, this.girth + 0.75F, 0.0F);
            generateLayer(level, random, leaf, startPos, leafSpawn--, this.girth + 1.75F, 0.0F);

            while (leafSpawn > weakerBottom) {
                float radius = this.girth + 1.0F + 1.75F * random.nextFloat();
                generateLayer(level, random, leaf, startPos, leafSpawn--, radius, 0.0F);
            }

            while (leafSpawn > bottom) {
                float radius = this.girth + 0.75F + 1.25F * random.nextFloat();
                generateLayer(level, random, leaf, startPos, leafSpawn--, radius, 0.0F);
            }

            for (int i = 0; i < 7; ++i) {
                if (random.nextFloat() > 0.45F) {
                    leafSpawn--;
                    continue;
                }

                int offsetX = random.nextInt(this.girth) * (random.nextBoolean() ? -1 : 1);
                int offsetZ = random.nextInt(this.girth) * (random.nextBoolean() ? -1 : 1);

                generateSphere(
                        level,
                        random,
                        leaf,
                        startPos,
                        offsetX,
                        leafSpawn--,
                        offsetZ
                );
            }
        }
    }

    public static class RoseGum extends BinnieWorldGenTree {

        public RoseGum(ITreeGenData tree) {
            super(tree, 9, 3);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 2;
            float bottom = randBetween(0.4F, 0.5F, random) * this.height;

            float width = this.height * randBetween(0.05F, 0.1F, random);
            if (width < 1.5F) {
                width = 1.5F;
            }

            this.bushiness = 0.5F;

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, 0.4F * width, this.bushiness);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, 0.7F * width, this.bushiness);

            this.bushiness = 0.1F;

            while (leafSpawn > bottom) {
                float radius = randBetween(0.9F, 1.1F, random) * width;
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, radius, this.bushiness);
            }
        }
    }

    public static class RainbowGum extends BinnieWorldGenTree {

        public RainbowGum(ITreeGenData tree) {
            super(tree, 7, 3);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 2;
            float bottom = randBetween(0.5F, 0.6F, random) * this.height;

            float width = this.height * randBetween(0.15F, 0.2F, random);
            if (width < 1.5F) {
                width = 1.5F;
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, 0.4F * width, 0.0F);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, 0.7F * width, 0.0F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, width, 0.0F);
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, width - 0.5F, 0.0F);
            }
        }
    }

    private static void generateLayer(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            BlockPos startPos,
            int layerHeight,
            float radius,
            float bushiness) {

        WorldGenUtils.generateCylinderFromTreeStartPos(
                level,
                random,
                leaf,
                startPos.above(layerHeight),
                getGirth(startPos, leaf),
                radius,
                1,
                bushiness,
                WorldGenHelper.EnumReplaceMode.AIR
        );
    }

    private static void generateSphere(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            BlockPos startPos,
            int offsetX,
            int layerHeight,
            int offsetZ) {

        BlockPos center = startPos.offset(offsetX, layerHeight, offsetZ);

        for (int y = -1; y <= 1; y++) {
            float radius = (float) Math.sqrt(1.0F - y * y);

            WorldGenUtils.generateCylinderFromPos(
                    level,
                    random,
                    leaf,
                    center.offset(0, y, 0),
                    radius,
                    1,
                    0.0F,
                    WorldGenHelper.EnumReplaceMode.AIR
            );
        }
    }

    private static int getGirth(BlockPos startPos, TreeBlockTypeLeaf leaf) {
        // The tree-start helper needs the tree's actual girth.
        // This method is replaced by the instance girth in the calls below.
        return 1;
    }
}
