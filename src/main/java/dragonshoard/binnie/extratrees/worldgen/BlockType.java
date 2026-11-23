
package dragonshoard.binnie.extratrees.worldgen;

import dragonshoard.forestry.api.world.ITreeGenData;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Random;

public class BlockType implements WorldGenBlockType {

    private final BlockState blockState;

    public BlockType(BlockState blockState) {
        this.blockState = blockState;
    }

    @Override
    public void setBlock(
            Level world,
            ITreeGenData tree,
            BlockPos pos,
            Random random
    ) {
        world.setBlock(pos, blockState, 2);
    }
}
