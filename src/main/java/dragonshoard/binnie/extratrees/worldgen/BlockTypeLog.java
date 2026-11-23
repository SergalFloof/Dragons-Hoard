
package dragonshoard.binnie.extratrees.worldgen;

import dragonshoard.forestry.api.world.ITreeGenData;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class BlockTypeLog implements WorldGenBlockType {

    private final ITreeGenData treeGenData;

    public BlockTypeLog(ITreeGenData treeGenData) {
        this.treeGenData = treeGenData;
    }

    @Override
    public void setBlock(
            Level world,
            ITreeGenData tree,
            BlockPos pos,
            RandomSource random
    ) {
        treeGenData.setLogBlock(world, pos, Direction.UP);
    }
}
