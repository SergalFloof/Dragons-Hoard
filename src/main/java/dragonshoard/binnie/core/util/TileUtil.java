package dragonshoard.binnie.core.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;

import javax.annotation.Nullable;

public final class TileUtil {

    private TileUtil() {
    }

    @Nullable
    public static <T> T getTile(Level world, BlockPos pos, Class<T> tileClass) {
        BlockEntity tileEntity = world.getBlockEntity(pos);

        if (tileClass.isInstance(tileEntity)) {
            return tileClass.cast(tileEntity);
        }

        return null;
    }

    public interface ITileAction<T> {
        void actOnTile(T tile);
    }

    /**
     * Performs an {@link ITileAction} on a tile if the tile exists.
     */
    public static <T> void actOnTile(
            Level world,
            BlockPos pos,
            Class<T> tileClass,
            ITileAction<T> tileAction
    ) {
        T tile = getTile(world, pos, tileClass);

        if (tile != null) {
            tileAction.actOnTile(tile);
        }
    }

    @Nullable
    public static <T> T getCapability(
            Level world,
            BlockPos pos,
            Capability<T> capability,
            @Nullable Direction facing
    ) {
        BlockEntity tileEntity = world.getBlockEntity(pos);

        if (tileEntity == null) {
            return null;
        }

        LazyOptional<T> optional = tileEntity.getCapability(capability, facing);
        return optional.resolve().orElse(null);
    }
}