
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.List;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenPoplar extends WorldGenTree {

    public WorldGenPoplar(ITreeGenData tree) {
        super(tree, 8, 3);
    }

    @Override
    protected void generateLeaves(
        Level level,
        RandomSource random,
        TreeBlockTypeLeaf leaf,
        List<BlockPos> branchEnds,
        BlockPos startPos
    ) {
        int leafSpawn = height + 1;
        float leafRadius = (girth - 1.0f) / 2.0f;

        while (leafSpawn > girth - 1) {
            WorldGenHelper.generateCylinderFromTreeStartPos(
                level,
                leaf,
                startPos.offset(0, leafSpawn--, 0),
                girth,
                leafRadius + girth,
                1,
                WorldGenHelper.EnumReplaceMode.SOFT
            );
        }
    }
    
    public static class Aspen extends WorldGenExtendedTree {

        public Aspen(ITreeGenData tree) {
            super(tree, 5, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height;

            final float bottom = randBetween(
                    this.height / 2,
                    this.height / 2 + 1,
                    random
            ) + 1;

            float width = this.height * randBetween(0.25F, 0.35F, random);

            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, 0.5F * width);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth,
                        randBetween(0.9F, 1.1F, random) * width);
            }

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, 0.8F * width);

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn, this.girth, 0.4F * width);
        }

        private void generateLayer(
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
}
