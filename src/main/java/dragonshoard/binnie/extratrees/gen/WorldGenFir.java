
package dragonshoard.binnie.extratrees.gen;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenFir {

    public static class DouglasFir extends BinnieWorldGenTree {

        public DouglasFir(ITreeGenData tree) {
            super(tree, 7, 3);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            int leafSpawn = this.height + 1;
            int patchyBottom = (int) (this.height / 2.5F);
            int bottom = 3 + random.nextInt(2);

            generateLayer(level, random, leaf, startPos, leafSpawn--, this.girth, 0.0F);

            generateLayer(level, random, leaf, startPos, leafSpawn--, this.girth + 2.0F, 0.0F);

            while (leafSpawn > patchyBottom) {
                if (random.nextFloat() < 0.45F) {
                    int offsetX = (this.girth - 1) * (random.nextBoolean() ? -1 : 1);
                    int offsetZ = (this.girth - 1) * (random.nextBoolean() ? -1 : 1);

                    generateOffsetLayer(
                            level, random, leaf, startPos,
                            leafSpawn, offsetX, offsetZ,
                            this.girth + 0.75F
                    );
                }

                generateLayer(
                        level, random, leaf, startPos,
                        leafSpawn--, this.girth + 2.9F, 0.0F
                );
            }

            while (leafSpawn > bottom) {
                float radius = this.girth + 2.3F - random.nextInt(2);
                generateLayer(level, random, leaf, startPos, leafSpawn--, radius, 0.0F);
            }

            generateLayer(level, random, leaf, startPos, leafSpawn--, this.girth + 1.0F, 0.0F);
            generateLayer(level, random, leaf, startPos, leafSpawn, this.girth - 0.2F, 0.0F);
        }
    }

    public static class SilverFir extends BinnieWorldGenTree {

        public SilverFir(ITreeGenData tree) {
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
            float bottom = randBetween(2.0F, 3.0F, random);

            float width = this.height / randBetween(2.5F, 3.0F, random);
            if (width > 7.0F) {
                width = 7.0F;
            }

            float coneHeight = leafSpawn - bottom;

            while (leafSpawn > bottom) {
                float radius = 1.0F - (leafSpawn - bottom) / coneHeight;
                radius *= width;

                generateLayer(
                        level, random, leaf, startPos,
                        (int) leafSpawn--, radius, 0.0F
                );
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, 0.7F * width, 0.0F);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn, 0.4F * width, 0.0F);
        }
    }

    public static class BalsamFir extends BinnieWorldGenTree {

        public BalsamFir(ITreeGenData tree) {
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
            final float bottom = 1.0F;

            float width = this.height / randBetween(2.0F, 2.5F, random);
            if (width > 7.0F) {
                width = 7.0F;
            }

            float coneHeight = leafSpawn - bottom;

            while (leafSpawn > bottom) {
                float radius = 1.0F - (leafSpawn - bottom) / coneHeight;
                radius *= width;

                generateLayer(
                        level, random, leaf, startPos,
                        (int) leafSpawn--, radius, 0.0F
                );
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, 0.7F * width, 0.0F);
            generateLayer(level, random, leaf, startPos, (int) leafSpawn, 0.4F * width, 0.0F);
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
                getGirthPlaceholder(),
                radius,
                1,
                bushiness,
                WorldGenHelper.EnumReplaceMode.AIR
        );
    }

    private static void generateOffsetLayer(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            BlockPos startPos,
            int layerHeight,
            int offsetX,
            int offsetZ,
            float radius) {

        BlockPos center = startPos.offset(
                thisCenterOffset(startPos, offsetX),
                layerHeight,
                thisCenterOffset(startPos, offsetZ)
        );

        WorldGenUtils.generateCylinderFromPos(
                level,
                random,
                leaf,
                center,
                radius,
                1,
                0.0F,
                WorldGenHelper.EnumReplaceMode.AIR
        );
    }

    private static int thisCenterOffset(BlockPos startPos, int offset) {
        return offset;
    }

    private static int getGirthPlaceholder() {
        return 1;
    }
}
