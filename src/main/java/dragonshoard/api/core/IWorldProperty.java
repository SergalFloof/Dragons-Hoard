package dragonshoard.api.core;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public interface IWorldProperty {

    boolean get(Level level, BlockPos blockPos);

    void clear();
}