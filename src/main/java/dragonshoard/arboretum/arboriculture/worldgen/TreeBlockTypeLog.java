package dragonshoard.arboretum.arboriculture.worldgen;

import dragonshoard.arboretum.api.world.ITreeGenData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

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