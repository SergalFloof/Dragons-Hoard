package dragonshoard.arboretum.api.apiculture.hives;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface IHiveGen {

    /**
     * Returns a position that the hive should try to generate at.
     * Returns null if the hive cannot be placed anywhere.
     */
    @Nullable
    BlockPos getPosForHive(Level level, int x, int z);

    /**
     * Returns true if the hive can be generated at this location.
     * Used for advanced conditions, such as checking whether the
     * ground below the hive is a certain type.
     */
    boolean isValidLocation(Level level, BlockPos pos);

    /**
     * Returns true if the hive can safely replace the block at this location.
     */
    boolean canReplace(BlockState blockState, Level level, BlockPos pos);
}
