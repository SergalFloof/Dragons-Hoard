
package dragonshoard.binnie.extratrees.gen;

import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenExtraTree;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenUtils;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenSpruce {

    public static class GiantSpruce extends WorldGenExtraTree {

        public GiantSpruce(final ITree tree) {
            super(tree, 15, 4);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 3;

            final float bottom = randBetween(3.0F, 4.0F, random);
            final float width = this.height / randBetween(2.5F, 3.0F, random);
            final float coneHeight = leafSpawn - bottom;

            while (leafSpawn > bottom) {
                float radius = 1.0F - (leafSpawn - bottom) / coneHeight;
                radius = 0.15F + 0.85F * radius;
                radius *= width;

                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, radius);
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, 0.7F * width);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn, this.girth, 0.4F * width);
        }
    }

    public static class AlpineSpruce extends WorldGenExtraTree {

        public AlpineSpruce(final ITree tree) {
            super(tree, 5, 3);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 5;

            final float bottom = randBetween(2.0F, 3.0F, random);
            final float width = this.height / randBetween(2.0F, 2.5F, random);
            final float coneHeight = leafSpawn - bottom;

            leafSpawn -= 2.0F;

            while (leafSpawn > bottom) {
                float radius = 1.0F - (leafSpawn - bottom) / coneHeight;
                radius *= radius;
                radius *= width;

                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, radius);
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, 0.7F * width);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn, this.girth, 0.4F * width);
        }
    }

    public static class WhiteSpruce extends WorldGenExtraTree {

        public WhiteSpruce(final ITree tree) {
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

            final float bottom = randBetween(2.0F, 3.0F, random);
            final float width = this.height / randBetween(2.2F, 2.5F, random);
            final float coneHeight = leafSpawn - bottom;

            while (leafSpawn > bottom) {
                float radius = 1.0F - (leafSpawn - bottom) / coneHeight;
                radius = (float) Math.sqrt(radius);
                radius *= width;

                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, radius);
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn, this.girth, 0.7F * width);
        }
    }

    public static class BlackSpruce extends WorldGenExtraTree {

        public BlackSpruce(final ITree tree) {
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

            final float bottom = randBetween(2.0F, 3.0F, random);
            final float width = this.height / randBetween(2.2F, 2.5F, random);
            final float coneHeight = leafSpawn - bottom;

            while (leafSpawn > bottom) {
                float radius = 1.0F - (leafSpawn - bottom) / coneHeight;
                radius = (float) Math.sqrt(radius);
                radius *= width;

                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, radius);
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn, this.girth, 0.7F * width);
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
