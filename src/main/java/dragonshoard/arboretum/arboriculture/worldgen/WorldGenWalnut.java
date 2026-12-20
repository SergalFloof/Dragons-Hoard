
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenWalnut extends WorldGenTree {

    public WorldGenWalnut(ITreeGenData tree) {
        super(tree, 7, 3);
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

        int branchHeight = height - 3;
        float branchSize = 2;

        while (branchHeight >= 3) {
            branchEnds.addAll(WorldGenHelper.generateBranches(
                level,
                random,
                wood,
                startPos.offset(0, branchHeight, 0),
                girth,
                0.2f,
                0.2f,
                (int) branchSize,
                1,
                0.5f
            ));

            branchHeight--;
            branchSize += 0.25f;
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
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 0.5f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 1.5f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 2.0f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        float branchSize = 2;

        while (leafSpawn >= 3) {
            int leafRadius = Math.min(4, (int) branchSize);

            for (BlockPos branchEnd : branchEnds) {
                WorldGenHelper.generateCircle(
                    level,
                    random,
                    branchEnd,
                    leafRadius,
                    2,
                    2,
                    leaf,
                    1.0f,
                    WorldGenHelper.EnumReplaceMode.SOFT
                );
            }

            leafSpawn--;
            branchSize += 0.25f;
        }
    }
    
    public static class BlackWalnut extends WorldGenExtendedTree {

        public BlackWalnut(ITreeGenData tree) {
            super(tree, 9, 6);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            int leafSpawn = this.height + 1;

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level, leaf, startPos.offset(0, leafSpawn--, 0),
                    this.girth, this.girth, 1, WorldGenHelper.EnumReplaceMode.AIR
            );

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level, leaf, startPos.offset(0, leafSpawn--, 0),
                    this.girth, this.girth + 1.6F, 1, WorldGenHelper.EnumReplaceMode.AIR
            );

            while (leafSpawn > 3) {
                WorldGenHelper.generateCylinderFromTreeStartPos(
                        level, leaf, startPos.offset(0, leafSpawn--, 0),
                        this.girth, this.girth + 1.8F, 1, WorldGenHelper.EnumReplaceMode.AIR
                );
            }

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level, leaf, startPos.offset(0, leafSpawn--, 0),
                    this.girth, this.girth + 0.7F, 1, WorldGenHelper.EnumReplaceMode.AIR
            );

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level, leaf, startPos.offset(0, leafSpawn, 0),
                    this.girth, this.girth - 0.2F, 1, WorldGenHelper.EnumReplaceMode.AIR
            );
        }
    }
    
    public static class Butternut extends WorldGenExtendedTree {

        public Butternut(ITreeGenData tree) {
            super(tree, 6, 3);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos) {

            int leafSpawn = this.height + 1;

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level, leaf, startPos.offset(0, leafSpawn--, 0),
                    this.girth, this.girth, 1, WorldGenHelper.EnumReplaceMode.AIR
            );

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level, leaf, startPos.offset(0, leafSpawn--, 0),
                    this.girth, this.girth + 0.9F, 1, WorldGenHelper.EnumReplaceMode.AIR
            );

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level, leaf, startPos.offset(0, leafSpawn--, 0),
                    this.girth, this.girth + 1.9F, 1, WorldGenHelper.EnumReplaceMode.AIR
            );

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level, leaf, startPos.offset(0, leafSpawn--, 0),
                    this.girth, this.girth + 2.9F, 1, WorldGenHelper.EnumReplaceMode.AIR
            );

            while (leafSpawn > 3) {
                WorldGenHelper.generateCylinderFromTreeStartPos(
                        level, leaf, startPos.offset(0, leafSpawn--, 0),
                        this.girth, this.girth + 2.9F, 1, WorldGenHelper.EnumReplaceMode.AIR
                );
            }

            if (random.nextBoolean()) {
                WorldGenHelper.generateCylinderFromTreeStartPos(
                        level, leaf, startPos.offset(0, leafSpawn, 0),
                        this.girth, this.girth + 1.9F, 1, WorldGenHelper.EnumReplaceMode.AIR
                );
            }
        }
    }
}
