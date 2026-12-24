package dragonshoard.api.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface ICustomRotationHandler {

    InteractionResult attemptRotation(
            Level level,
            BlockPos pos,
            BlockState state,
            Direction direction
    );
}