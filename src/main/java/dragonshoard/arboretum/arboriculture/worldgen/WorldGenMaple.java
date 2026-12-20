
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenMaple extends WorldGenTree {

    public WorldGenMaple(ITreeGenData tree) {
        super(tree, 7, 5);
    }

    @Override
    public Set<BlockPos> generateTrunk(Level level, RandomSource random, TreeBlockTypeLog wood, BlockPos startPos) {
        WorldGenHelper.generateTreeTrunk(
            level, random, wood, startPos, height, girth, 0, 0, null, 0
        );

        Set<BlockPos> branchCoords = new HashSet<>();

        for (int yBranch = 2; yBranch < height - 2; yBranch++) {
            branchCoords.addAll(WorldGenHelper.generateBranches(
                level,
                random,
                wood,
                startPos.offset(0, yBranch, 0),
                girth,
                0.15f,
                0.25f,
                Math.round((height - yBranch) * 0.25f),
                1,
                0.25f
            ));
        }

        return branchCoords;
    }

    @Override
    protected void generateLeaves(
        Level level,
        RandomSource random,
        TreeBlockTypeLeaf leaf,
        List<BlockPos> branchEnds,
        BlockPos startPos
    ) {
        for (BlockPos branchEnd : branchEnds) {
            WorldGenHelper.generateCylinderFromPos(
                level,
                leaf,
                branchEnd,
                2 + girth,
                2,
                WorldGenHelper.EnumReplaceMode.AIR
            );
        }

        int leafSpawn = height + 1;
        float diameterChange = (float) 1 / height;
        int leafSpawned = 2;

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 1.0f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        while (leafSpawn > 1) {
            WorldGenHelper.generateCylinderFromTreeStartPos(
                level, leaf, startPos.offset(0, leafSpawn--, 0),
                girth, 3 * diameterChange * leafSpawned + girth,
                1, WorldGenHelper.EnumReplaceMode.SOFT
            );

            WorldGenHelper.generateCylinderFromTreeStartPos(
                level, leaf, startPos.offset(0, leafSpawn--, 0),
                girth, 2 * diameterChange * leafSpawned + girth,
                1, WorldGenHelper.EnumReplaceMode.SOFT
            );

            leafSpawned += 2;
        }
    }
    
    public static class RedMaple extends WorldGenExtendedTree {

        public RedMaple(ITreeGenData tree) {
            super(tree, 5, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 2;

            final float bottom = randBetween(1.0F, 2.0F, random);
            final float bottom2 = (this.height + bottom) / 2.0F;

            float width = 2.0F;

            generateLayer(level, random, leaf, startPos,
                    (int) leafSpawn--, this.girth, 0.4F * width);

            while (leafSpawn > bottom2) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width);

                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width - 0.4F);
            }

            width += 0.6F;

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width);

                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn--, this.girth, width - 0.4F);
            }

            if (leafSpawn == bottom) {
                generateLayer(level, random, leaf, startPos,
                        (int) leafSpawn, this.girth, width - 0.6F);
            }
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
