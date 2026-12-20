package dragonshoard.arboretum.arboriculture.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class TreeBlockType implements ITreeBlockType {

    private final BlockState blockState;

    public TreeBlockType(BlockState blockState) {
        this.blockState = blockState;
    }

    @Override
    public void setDirection(Direction direction) {
    }

    @Override
    public boolean setBlock(Level level, BlockPos pos) {
        return level.setBlock(pos, blockState, 3);
    }

    public BlockState getBlockState() {
        return blockState;
    }
}