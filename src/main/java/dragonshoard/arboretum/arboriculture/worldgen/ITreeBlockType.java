package dragonshoard.arboretum.arboriculture.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

public interface ITreeBlockType {

    void setDirection(Direction direction);

    boolean setBlock(Level level, BlockPos pos);
}