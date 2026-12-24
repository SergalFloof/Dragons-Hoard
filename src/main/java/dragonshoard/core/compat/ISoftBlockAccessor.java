
package dragonshoard.core.compat;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface ISoftBlockAccessor {

    @Nullable
    BlockEntity getTile(Level world, BlockPos pos, boolean force);

    BlockState getState(Level world, BlockPos pos, boolean force);
}
