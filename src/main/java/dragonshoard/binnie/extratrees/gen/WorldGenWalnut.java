
package dragonshoard.binnie.extratrees.gen;

import java.util.List;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenExtraTree;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;
import dragonshoard.forestry.core.worldgen.WorldGenHelper.EnumReplaceMode;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenWalnut {

    // TODO: Check whether these generators are still used.

    public static class BlackWalnut extends WorldGenExtraTree {

        public BlackWalnut(ITreeGenData tree) {
            super(tree, 9, 6);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos
        ) {
            int leafSpawn = this.height + 1;

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level, leaf, startPos.offset(0, leafSpawn--, 0),
                    this.girth, this.girth, 1, EnumReplaceMode.AIR
            );

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level, leaf, startPos.offset(0, leafSpawn--, 0),
                    this.girth, this.girth + 1.6F, 1, EnumReplaceMode.AIR
            );

            while (leafSpawn > 3) {
                WorldGenHelper.generateCylinderFromTreeStartPos(
                        level, leaf, startPos.offset(0, leafSpawn--, 0),
                        this.girth, this.girth + 1.8F, 1, EnumReplaceMode.AIR
                );
            }

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level, leaf, startPos.offset(0, leafSpawn--, 0),
                    this.girth, this.girth + 0.7F, 1, EnumReplaceMode.AIR
            );

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level, leaf, startPos.offset(0, leafSpawn, 0),
                    this.girth, this.girth - 0.2F, 1, EnumReplaceMode.AIR
            );
        }
    }

    public static class Butternut extends WorldGenExtraTree {

        public Butternut(ITreeGenData tree) {
            super(tree, 6, 3);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos
        ) {
            int leafSpawn = this.height + 1;

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level, leaf, startPos.offset(0, leafSpawn--, 0),
                    this.girth, this.girth, 1, EnumReplaceMode.AIR
            );

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level, leaf, startPos.offset(0, leafSpawn--, 0),
                    this.girth, this.girth + 0.9F, 1, EnumReplaceMode.AIR
            );

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level, leaf, startPos.offset(0, leafSpawn--, 0),
                    this.girth, this.girth + 1.9F, 1, EnumReplaceMode.AIR
            );

            WorldGenHelper.generateCylinderFromTreeStartPos(
                    level, leaf, startPos.offset(0, leafSpawn--, 0),
                    this.girth, this.girth + 2.9F, 1, EnumReplaceMode.AIR
            );

            while (leafSpawn > 3) {
                WorldGenHelper.generateCylinderFromTreeStartPos(
                        level, leaf, startPos.offset(0, leafSpawn--, 0),
                        this.girth, this.girth + 2.9F, 1, EnumReplaceMode.AIR
                );
            }

            if (random.nextBoolean()) {
                WorldGenHelper.generateCylinderFromTreeStartPos(
                        level, leaf, startPos.offset(0, leafSpawn, 0),
                        this.girth, this.girth + 1.9F, 1, EnumReplaceMode.AIR
                );
            }
        }
    }
}
