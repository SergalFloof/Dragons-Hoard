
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

public class WorldGenTilia {

    public static class Basswood extends WorldGenExtraTree {

        public Basswood(final ITree tree) {
            super(tree, 6, 3);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 1;

            final float bottom = randBetween(2.0F, 3.0F, random);
            final float width = this.height * randBetween(0.4F, 0.5F, random);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, 0.3F * width);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, 0.8F * width);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth,
                        randBetween(0.95F, 1.05F, random) * width);
            }

            final float h4 = leafSpawn;
            leafSpawn = h4 - 1.0F;

            generateLayer(level, random, leaf, startPos,
                    (int) h4, this.girth, 0.7F * width);

            final float h5 = leafSpawn;

            generateLayer(level, random, leaf, startPos,
                    (int) h5, this.girth, 0.4F * width);
        }
    }

    public static class WhiteBasswood extends WorldGenExtraTree {

        public WhiteBasswood(final ITree tree) {
            super(tree, 6, 3);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 1;

            final float bottom = randBetween(2.0F, 3.0F, random);
            final float width = this.height * randBetween(0.4F, 0.5F, random);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, 0.3F * width);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, 0.8F * width);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth,
                        randBetween(0.95F, 1.05F, random) * width);
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, 0.7F * width);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn, this.girth, 0.4F * width);
        }
    }

    public static class CommonLime extends WorldGenExtraTree {

        public CommonLime(final ITree tree) {
            super(tree, 7, 4);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 1;

            final float bottom = randBetween(2.0F, 3.0F, random);
            final float width = this.height * randBetween(0.45F, 0.55F, random);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, 0.3F * width);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, 0.8F * width);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth,
                        randBetween(0.95F, 1.05F, random) * width);
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, 0.7F * width);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn, this.girth, 0.4F * width);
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
