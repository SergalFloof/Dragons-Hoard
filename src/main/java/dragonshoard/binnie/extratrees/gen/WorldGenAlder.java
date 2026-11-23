
package dragonshoard.binnie.extratrees.gen;

import java.util.List;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenAlder {

    public static class CommonAlder extends BinnieWorldGenTree {

        public CommonAlder(ITreeGenData tree) {
            super(tree, 5, 2);
        }

        @Override
        protected void generateLeaves(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                List<BlockPos> branchEnds,
                BlockPos startPos
        ) {
            float leafSpawn = this.height + 1;
            float bottom = WorldGenUtils.randBetween(random, 1, 2);

            WorldGenUtils.generateCylinderFromTreeStartPos(
                    level, random, leaf, startPos, this.girth,
                    this.girth + 0.5F, (int) leafSpawn--, 0.0F,
                    dragonshoard.forestry.core.worldgen.WorldGenHelper.EnumReplaceMode.AIR
            );

            WorldGenUtils.generateCylinderFromTreeStartPos(
                    level, random, leaf, startPos, this.girth,
                    this.girth + 1.75F, (int) leafSpawn--, 0.0F,
                    dragonshoard.forestry.core.worldgen.WorldGenHelper.EnumReplaceMode.AIR
            );

            while (leafSpawn > bottom) {
                WorldGenUtils.generateCylinderFromTreeStartPos(
                        level, random, leaf, startPos, this.girth,
                        this.girth + 2.25F, (int) leafSpawn--, 0.0F,
                        dragonshoard.forestry.core.worldgen.WorldGenHelper.EnumReplaceMode.AIR
                );

                WorldGenUtils.generateCylinderFromTreeStartPos(
                        level, random, leaf, startPos, this.girth,
                        this.girth + 2.0F, (int) leafSpawn--, 0.0F,
                        dragonshoard.forestry.core.worldgen.WorldGenHelper.EnumReplaceMode.AIR
                );
            }

            WorldGenUtils.generateCylinderFromTreeStartPos(
                    level, random, leaf, startPos, this.girth,
                    this.girth + 1.75F, (int) leafSpawn, 0.0F,
                    dragonshoard.forestry.core.worldgen.WorldGenHelper.EnumReplaceMode.AIR
            );
        }
    }
}
