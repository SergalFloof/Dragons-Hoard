
package dragonshoard.binnie.extratrees.gen;

import java.util.List;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.core.worldgen.WorldGenHelper.EnumReplaceMode;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenConifer {

    private static final float BUSHINESS = 0.0F;
    private static final EnumReplaceMode REPLACE_MODE = EnumReplaceMode.AIR;

    public static class WesternHemlock extends BinnieWorldGenTree {

        public WesternHemlock(ITreeGenData tree) {
            super(tree, 7, 3);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos
        ) {
            float leafSpawn = this.height + this.girth * 4;
            float bottom = randBetween(2, 3, random);
            float coneHeight = leafSpawn - bottom;

            float width = this.girth * this.height / 3;
            if (width > 9) {
                width = 9;
            }

            while (leafSpawn > bottom) {
                float radius = 1.0F - (leafSpawn - bottom) / coneHeight;
                radius *= width;

                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, radius);
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, this.girth + width * 0.7F);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn, this.girth + width * 0.4F);
        }
    }

    public static class Cypress extends BinnieWorldGenTree {

        public Cypress(ITreeGenData tree) {
            super(tree, 6, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos
        ) {
            float leafSpawn = this.height + 2;
            final float bottom = 1.0F;

            float width = this.height * randBetween(0.15F, 0.2F, random);
            if (width > 7.0F) {
                width = 7.0F;
            }

            final float coneHeight = leafSpawn - bottom;

            while (leafSpawn > bottom) {
                float radius = 1.0F - (leafSpawn - bottom) / coneHeight;
                radius *= width - 1.0F;
                radius++;

                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, radius);
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, 0.7F * width);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn, 0.4F * width);
        }
    }

    public static class Yew extends BinnieWorldGenTree {

        public Yew(ITreeGenData tree) {
            super(tree, 5, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos
        ) {
            float leafSpawn = this.height + 2;
            final float bottom = randBetween(1, 2, random);

            float width = this.height * randBetween(0.7F, 0.75F, random);
            if (width > 7.0F) {
                width = 7.0F;
            }

            final float coneHeight = leafSpawn - bottom;

            while (leafSpawn > bottom) {
                float radius = 1.0F - (leafSpawn - bottom) / coneHeight;
                radius *= 2.0F - radius;
                radius *= width;

                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, radius);
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn, 0.7F * width);
        }
    }

    public static class Cedar extends BinnieWorldGenTree {

        public Cedar(ITreeGenData tree) {
            super(tree, 6, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos
        ) {
            float leafSpawn = this.height + 3;
            final float bottom = randBetween(2, 3, random);

            float width = this.height * randBetween(0.7F, 0.75F, random);
            if (width > 7.0F) {
                width = 7.0F;
            }

            final float coneHeight = leafSpawn - bottom;

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, this.girth);
            }

            for (leafSpawn = this.height + 3;
                    leafSpawn > bottom;
                    leafSpawn += 1 + random.nextInt(2)) {

                float cone = 1.0F - (leafSpawn - bottom) / coneHeight;

                float radius = (0.7F + random.nextFloat() * 0.3F) * width;
                float xOffset = (-width + random.nextFloat() * 2.0F * width) / 2.0F;
                float zOffset = (-width + random.nextFloat() * 2.0F * width) / 2.0F;

                cone *= 2.0F - cone;
                xOffset *= cone;
                zOffset *= cone;
                radius *= cone;

                if (radius < 2.0F) {
                    radius = 2.0F;
                }

                if (xOffset > radius / 2.0F) {
                    xOffset = radius / 2.0F;
                }

                if (zOffset > radius / 2.0F) {
                    zOffset = radius / 2.0F;
                }

                generateOffsetLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, xOffset, zOffset, 0.7F * radius);

                generateOffsetLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, xOffset, zOffset, radius);

                generateOffsetLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, xOffset, zOffset, 0.5F * radius);
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn, 0.7F * width);
        }
    }

    public static class LoblollyPine extends BinnieWorldGenTree {

        public LoblollyPine(ITreeGenData tree) {
            super(tree, 6, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos
        ) {
            float leafSpawn = this.height + 2;
            final float bottom = this.height * randBetween(0.65F, 0.7F, random);

            float width = this.height * randBetween(0.25F, 0.3F, random);
            if (width > 7.0F) {
                width = 7.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, 0.6F * width);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width);
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn, 0.7F * width);
        }
    }

    public static class MonkeyPuzzle extends BinnieWorldGenTree {

        public MonkeyPuzzle(ITreeGenData tree) {
            super(tree, 9, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos
        ) {
            float leafSpawn = this.height + 2;

            float width = this.height * randBetween(0.4F, 0.45F, random);
            if (width > 7.0F) {
                width = 7.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, 0.35F * width);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, 0.55F * width);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, 0.75F * width);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, 0.9F * width);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn, 0.5F * width);
        }
    }

    private static float randBetween(RandomSource random, float min, float max) {
        return min + random.nextFloat() * (max - min);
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

    private static void generateOffsetLayer(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            BlockPos startPos,
            int girth,
            int layerHeight,
            float xOffset,
            float zOffset,
            float radius
    ) {
        float centerOffset = (girth - 1) / 2.0F;

        BlockPos center = BlockPos.containing(
                startPos.getX() + centerOffset + xOffset,
                startPos.getY() + layerHeight,
                startPos.getZ() + centerOffset + zOffset
        );

        WorldGenUtils.generateCylinderFromPos(
                level,
                random,
                leaf,
                center,
                radius,
                1,
                BUSHINESS,
                REPLACE_MODE
        );
    }
}
