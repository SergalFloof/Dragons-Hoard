package dragonshoard.core.cache;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public interface ITileCache {

    void invalidate();

    @Nullable
    TileCacheRet getTile(BlockPos pos);

    @Nullable
    TileCacheRet getTile(Direction offset);

    enum TileCacheState {
        CACHED,
        NOT_CACHED,
        NOT_PRESENT
    }
}