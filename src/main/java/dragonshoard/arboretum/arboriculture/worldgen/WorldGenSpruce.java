
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.arboriculture.worldgen.WorldGenExtendedTree;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenSpruce extends WorldGenTree {

    public WorldGenSpruce(ITreeGenData tree) {
        super(tree, 5, 3);
    }

    @Override
    public Set<BlockPos> generateTrunk(
        Level level,
        RandomSource random,
        TreeBlockTypeLog wood,
        BlockPos startPos
    ) {
        WorldGenHelper.generateTreeTrunk(
            level, random, wood, startPos, height, girth, 0, 0, null, 0
        );

        Set<BlockPos> branchEnds = new HashSet<>();

        int branchSpawn = height - 1;
        int branchWidth = height / 4;

        while (branchSpawn > 2) {
            branchEnds.addAll(WorldGenHelper.generateBranches(
                level,
                random,
                wood,
                startPos.offset(0, branchSpawn, 0),
                girth,
                0.2f,
                0.5f,
                branchWidth,
                1,
                1.0f
            ));

            branchSpawn -= 2;
            branchWidth++;
        }

        return branchEnds;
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

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level,
            leaf,
            startPos.offset(0, leafSpawn--, 0),
            girth,
            girth,
            1,
            WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level,
            leaf,
            startPos.offset(0, leafSpawn--, 0),
            girth,
            1.0f + girth,
            1,
            WorldGenHelper.EnumReplaceMode.SOFT
        );

        int leafRadius = 4;

        for (BlockPos branchEnd : branchEnds) {
            WorldGenHelper.generateCircle(
                level,
                random,
                branchEnd,
                leafRadius,
                3,
                2,
                leaf,
                1.0f,
                WorldGenHelper.EnumReplaceMode.SOFT
            );
        }

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level,
            leaf,
            startPos.offset(0, leafSpawn--, 0),
            girth,
            2.0f + girth,
            1,
            WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level,
            leaf,
            startPos.offset(0, leafSpawn, 0),
            girth,
            1.0f + girth,
            1,
            WorldGenHelper.EnumReplaceMode.SOFT
        );
    }
    
    public static class GiantSpruce extends WorldGenExtendedTree {

        public GiantSpruce(ITreeGenData tree) {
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
    

    public static class AlpineSpruce extends WorldGenExtendedTree {

        public AlpineSpruce(ITreeGenData tree) {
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

    public static class WhiteSpruce extends WorldGenExtendedTree {

        public WhiteSpruce(ITreeGenData tree) {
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

    public static class BlackSpruce extends WorldGenExtendedTree {

        public BlackSpruce(ITreeGenData tree) {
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
