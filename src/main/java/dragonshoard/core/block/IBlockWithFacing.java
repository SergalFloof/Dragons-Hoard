package dragonshoard.core.block;

import dragonshoard.api.blocks.ICustomRotationHandler;
import dragonshoard.core.util.RotationUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public interface IBlockWithFacing extends ICustomRotationHandler {

    default boolean canFaceVertically() {
        return false;
    }

    default Property<Direction> getFacingProperty() {
        return canFaceVertically()
                ? BlockBCBase_Neptune.BLOCK_FACING_6
                : BlockBCBase_Neptune.PROP_FACING;
    }

    default boolean canBeRotated(
            Level level,
            BlockPos pos,
            BlockState state
    ) {
        return true;
    }

    @Override
    default InteractionResult attemptRotation(
            Level level,
            BlockPos pos,
            BlockState state,
            Direction sideWrenched
    ) {
        if (!canBeRotated(level, pos, state)) {
            return InteractionResult.FAIL;
        }

        Direction currentFacing = state.getValue(getFacingProperty());

        Direction newFacing = canFaceVertically()
                ? RotationUtil.rotateAll(currentFacing)
                : currentFacing.getClockWise();

        level.setBlock(
                pos,
                state.setValue(getFacingProperty(), newFacing),
                3
        );

        return InteractionResult.SUCCESS;
    }
}