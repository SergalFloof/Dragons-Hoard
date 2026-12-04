
package dragonshoard.binnie.extratrees.gen;

import dragonshoard.binnie.extratrees.worldgen.BlockTypeLog;
import dragonshoard.binnie.extratrees.worldgen.WorldGenBlockType;
import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenExtraTree;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenUtils;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenDefault extends WorldGenExtraTree {

    public WorldGenDefault(final ITreeGenData tree) {
        super(tree, 5, 2);
    }

    @Override
    protected void generateLeaves(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            List<BlockPos> branchEnds,
            BlockPos startPos) {

        int leafSpawn = this.height + 1;

        generateLayer(level, random, leaf, startPos, leafSpawn--, 1.0F);
        generateLayer(level, random, leaf, startPos, leafSpawn--, 1.5F);
        generateLayer(level, random, leaf, startPos, leafSpawn--, 2.9F);
        generateLayer(level, random, leaf, startPos, leafSpawn, 2.9F);
    }

    private void generateLayer(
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
                this.girth,
                radius,
                1,
                0,
                WorldGenHelper.EnumReplaceMode.AIR
        );
    }


    public WorldGenBlockType getWood() {
        return new BlockTypeLog(this.treeGen);
    }
}
