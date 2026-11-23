
package dragonshoard.binnie.extratrees.gen;

import dragonshoard.forestry.api.arboriculture.ITreeModifier;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLog;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenArboriculture;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;
import dragonshoard.forestry.core.worldgen.WorldGenHelper.EnumReplaceMode;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenShrub {

    public static class Shrub extends WorldGenArboriculture {

        private static final int MIN_HEIGHT = 1;
        private static final int MAX_HEIGHT = 10;

        protected int girth;
        protected int height;

        public Shrub(ITreeGenData tree) {
            super(tree);
        }

        @Override
        public Set<BlockPos> generateTrunk(
                Level level,
                RandomSource random,
                TreeBlockTypeLog wood,
                BlockPos startPos) {

            WorldGenHelper.generateTreeTrunk(
                    level,
                    random,
                    wood,
                    startPos,
                    height,
                    girth,
                    0,
                    0,
                    null,
                    0
            );

            return Collections.emptySet();
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height;

            generateLeafLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, girth);

            generateLeafLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, girth + 1.0F);

            int i = 0;

            while (leafSpawn >= 0.0F) {
                generateLeafLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, girth + 2.0F + i);
                i++;
            }
        }

        private void generateLeafLayer(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                BlockPos startPos,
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
                    EnumReplaceMode.SOFT
            );
        }

        @Override
        protected void generateExtras(
                Level level,
                RandomSource random,
                BlockPos startPos) {
        }

        @Override
        @Nullable
        public BlockPos getValidGrowthPos(Level level, BlockPos pos) {
            return tree.canGrow(level, pos, girth, height);
        }

        @Override
        public final void preGenerate(
                Level level,
                RandomSource random,
                BlockPos startPos) {

            super.preGenerate(level, random, startPos);

            height = determineHeight(level, random, 1, 1);
            girth = tree.getGirth();
        }

        private int determineHeight(
                Level level,
                RandomSource random,
                int required,
                int variation) {

            ITreeModifier treeModifier =
                    TreeManager.treeRoot.getTreekeepingMode(level);

            int baseHeight = required + random.nextInt(variation);

            int modifiedHeight = Math.round(
                    baseHeight
                            * tree.getHeightModifier()
                            * treeModifier.getHeightModifier(tree.getGenome(), 1.0F)
            );

            return modifiedHeight < MIN_HEIGHT
                    ? MIN_HEIGHT
                    : Math.min(modifiedHeight, MAX_HEIGHT);
        }
    }
}
