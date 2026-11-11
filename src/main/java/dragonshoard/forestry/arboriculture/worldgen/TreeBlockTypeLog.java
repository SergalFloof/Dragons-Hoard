package dragonshoard.forestry.arboriculture.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.world.ITreeGenData;

public class TreeBlockTypeLog implements ITreeBlockType {

    private final ITreeGenData tree;
    private Direction direction = Direction.UP;

    public TreeBlockTypeLog(ITreeGenData tree) {
        this.tree = tree;
    }

    @Override
    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    @Override
    public boolean setBlock(Level level, BlockPos pos) {
        return tree.setLogBlock(level, pos, direction);
    }
}