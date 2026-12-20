
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

/**
 * This is a dummy and needs to be replaced with something proper.
 */
public class WorldGenJungle extends WorldGenTreeVanilla {

    public WorldGenJungle(ITreeGenData tree) {
        super(tree);
    }

    @Override
    public Set<BlockPos> generateTrunk(Level level, RandomSource random, TreeBlockTypeLog wood, BlockPos startPos) {
        int height = this.height;
        float vinesChance = 0.0f;

        if (girth >= 2) {
            height *= 1.5f;
            vinesChance = 0.8f;
        }

        WorldGenHelper.generateTreeTrunk(
            level,
            random,
            wood,
            startPos,
            height,
            girth,
            0,
            vinesChance,
            null,
            0
        );

        Set<BlockPos> branchCoords = new HashSet<>();

        if (height > 10) {
            int branchSpawn = 6;

            while (branchSpawn < height - 2) {
                branchCoords.addAll(WorldGenHelper.generateBranches(
                    level,
                    random,
                    wood,
                    startPos.offset(0, branchSpawn, 0),
                    girth,
                    0.5f,
                    0.0f,
                    2,
                    1,
                    0.25f
                ));

                branchSpawn += random.nextInt(4);
            }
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
        int height = this.height;

        if (girth >= 2) {
            height *= 1.5f;
        }

        for (BlockPos branchEnd : branchEnds) {
            WorldGenHelper.generateCylinderFromPos(
                level,
                leaf,
                branchEnd,
                girth,
                1,
                WorldGenHelper.EnumReplaceMode.AIR
            );
        }

        int leafSpawn = height + 1;
        float canopyRadiusMultiplier = height / 7.0f;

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
            0.5f * canopyRadiusMultiplier + girth,
            1,
            WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level,
            leaf,
            startPos.offset(0, leafSpawn--, 0),
            girth,
            1.9f * canopyRadiusMultiplier + girth,
            1,
            WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level,
            leaf,
            startPos.offset(0, leafSpawn, 0),
            girth,
            1.9f * canopyRadiusMultiplier + girth,
            1,
            WorldGenHelper.EnumReplaceMode.SOFT
        );
    }
    
    public static class Brazilwood extends WorldGenExtendedTree {

        public Brazilwood(ITreeGenData tree) {
            super(tree, 4, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height;
            final float bottom = 1.0F;

            float width = this.height * randBetween(0.15F, 0.2F, random);
            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 0.8F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width);
            }
        }
        
       
    }
    
    public static class Logwood extends WorldGenExtendedTree {

        public Logwood(ITreeGenData tree) {
            super(tree, 4, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height;
            final float bottom = randBetween(1.0F, 2.0F, random);

            float width = this.height * randBetween(0.25F, 0.3F, random);
            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 1.0F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width);

                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width - 0.7F);
            }
        }
    }
    
    public static class Rosewood extends WorldGenExtendedTree {

        public Rosewood(ITreeGenData tree) {
            super(tree, 6, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 1;
            final float bottom = randBetween(1.0F, 2.0F, random);

            float width = this.height * randBetween(0.2F, 0.25F, random);
            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 1.0F);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 0.5F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width);

                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width - 0.7F);
            }
        }
    }
    
    public static class Purpleheart extends WorldGenExtendedTree {

        public Purpleheart(ITreeGenData tree) {
            super(tree, 7, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 1;

            float width = this.height * randBetween(0.2F, 0.25F, random);
            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 1.0F);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 0.5F);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn, width - 0.7F);
        }
    }
    
    public static class OsangeOrange extends WorldGenExtendedTree {

        public OsangeOrange(ITreeGenData tree) {
            super(tree, 5, 1);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height;
            final float bottom = randBetween(1.0F, 2.0F, random);

            float width = this.height * randBetween(0.2F, 0.25F, random);
            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 1.0F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width - 0.6F);
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn, width);
        }
    }
    
    public static class OldFustic extends WorldGenExtendedTree {

        public OldFustic(ITreeGenData tree) {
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
            final float bottom = randBetween(1.0F, 2.0F, random);

            float width = this.height * randBetween(0.25F, 0.3F, random);
            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 0.7F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width);

                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width - 0.5F);
            }
        }
    }
    
    public static class Coffee extends WorldGenExtendedTree {

        public Coffee(ITreeGenData tree) {
            super(tree, 3, 1);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height;
            final float bottom = 1.0F;

            float width = this.height * randBetween(0.25F, 0.3F, random);
            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 0.5F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width);
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn, width - 0.3F);
        }
    }
    
    public static class BrazilNut extends WorldGenExtendedTree {

        public BrazilNut(ITreeGenData tree) {
            super(tree, 7, 1);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height + 1;
            final float bottom = this.height - 3;

            float width = this.height * randBetween(0.25F, 0.3F, random);
            if (width < 2.0F) {
                width = 2.0F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 1.0F);

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 0.5F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width);
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn, width - 0.5F);
        }
    }
    
    public static class Shrub15 extends WorldGenExtendedTree {

        public Shrub15(ITreeGenData tree) {
            super(tree, 4, 1);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            float leafSpawn = this.height;
            final float bottom = 1.0F;

            float width = this.height * randBetween(0.15F, 0.2F, random);
            if (width < 1.5F) {
                width = 1.5F;
            }

            generateLayer(level, random, leaf, startPos, this.girth,
                    (int) leafSpawn--, width - 0.8F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, this.girth,
                        (int) leafSpawn--, width);
            }
        }
    }
    
    private static void generateLayer(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            BlockPos startPos,
            int girth,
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
                WorldGenHelper.EnumReplaceMode.AIR
        );
    }
}
