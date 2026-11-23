
package dragonshoard.binnie.extratrees.gen;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenSorbus {

    public static class Whitebeam extends BinnieWorldGenTree {

        public Whitebeam(ITreeGenData tree) {
            super(tree, 5, 3);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            int leafSpawn = this.height + 1;

            final float bottom = randBetween(2.0F, 3.0F, random);
            final float width = this.height * randBetween(0.5F, 0.6F, random);

            generateLayer(level, random, leaf, startPos,
                    leafSpawn--, this.girth, 0.4F * width);

            generateLayer(level, random, leaf, startPos,
                    leafSpawn--, this.girth, 0.6F * width);

            generateLayer(level, random, leaf, startPos,
                    leafSpawn--, this.girth, 0.8F * width);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos,
                        leafSpawn--, this.girth,
                        randBetween(0.95F, 1.05F, random) * width);
            }

            generateLayer(level, random, leaf, startPos,
                    leafSpawn, this.girth, 0.7F * width);
        }
    }

    public static class Rowan extends BinnieWorldGenTree {

        public Rowan(ITreeGenData tree) {
            super(tree, 5, 3);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            int leafSpawn = this.height + 1;

            final float bottom = randBetween(2.0F, 3.0F, random);
            final float width = this.height * randBetween(0.5F, 0.6F, random);

            generateLayer(level, random, leaf, startPos,
                    leafSpawn--, this.girth, 0.5F * width);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos,
                        leafSpawn--, this.girth,
                        randBetween(0.95F, 1.05F, random) * width);
            }

            generateLayer(level, random, leaf, startPos,
                    leafSpawn, this.girth, 0.7F * width);
        }
    }

    public static class ServiceTree extends BinnieWorldGenTree {

        public ServiceTree(ITreeGenData tree) {
            super(tree, 8, 6);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            int leafSpawn = this.height + 1;

            generateLayer(level, random, leaf, startPos,
                    leafSpawn--, this.girth, 1.0F);

            generateLayer(level, random, leaf, startPos,
                    leafSpawn--, this.girth, 1.5F);

            while (leafSpawn > 2) {
                generateLayer(level, random, leaf, startPos,
                        leafSpawn--, this.girth,
                        2.4F + random.nextFloat() * 0.7F);
            }

            generateLayer(level, random, leaf, startPos,
                    leafSpawn, this.girth, 2.9F);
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
