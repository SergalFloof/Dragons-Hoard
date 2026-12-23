package dragonshoard.api.pipes.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public interface ICustomPipeConnection {

    float getExtension(
            BlockAndTintGetter level,
            BlockPos blockPos,
            Direction direction,
            BlockState blockState
    );
}