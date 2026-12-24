
package dragonshoard.core.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.fml.ModList;

public class CompatManager {

    public static final ISoftBlockAccessor blockAccessor;

    public static BlockEntity getTile(Level world, BlockPos pos, boolean force) {
        return blockAccessor.getTile(world, pos, force);
    }

    public static BlockState getState(Level world, BlockPos pos, boolean force) {
        return blockAccessor.getState(world, pos, force);
    }

    static {
        if (ModList.get().isLoaded("cubicchunks")) {
            blockAccessor = DefaultBlockAccessor.DIRECT;
        } else {
            blockAccessor = DefaultBlockAccessor.VIA_CHUNK;
        }
    }
}
