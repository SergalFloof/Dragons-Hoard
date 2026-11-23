
package dragonshoard.binnie.extratrees.gen;

import java.util.List;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.core.worldgen.WorldGenHelper.EnumReplaceMode;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenAsh {

    public static class CommonAsh extends BinnieWorldGenTree {

        public CommonAsh(ITreeGenData tree) {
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
            float bottom = WorldGenUtils.randBetween(random, 2, 3);

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth + 0.75F);

            while (leafSpawn > bottom) {
                generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth + 1.25F);
            }

            generateLayer(level, random, leaf, startPos, (int) leafSpawn--, this.girth + 0.25F);
        }

        private void generateLayer(
                Level level,
                RandomSource random,
                TreeBlockTypeLeaf leaf,
                BlockPos startPos,
                int height,
                float radius
        ) {
            WorldGenUtils.generateCylinderFromTreeStartPos(
                    level,
                    random,
                    leaf,
                    startPos,
                    this.girth,
                    radius,
                    1,
                    0.0F,
                    EnumReplaceMode.AIR
            );
        }
    }
}
