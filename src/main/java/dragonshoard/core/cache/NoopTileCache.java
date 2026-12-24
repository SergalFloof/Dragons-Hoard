package dragonshoard.core.cache;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public enum NoopTileCache implements ITileCache {
    INSTANCE;

    @Override
    public void invalidate() {
    }

    @Override
    @Nullable
    public TileCacheRet getTile(BlockPos pos) {
        return null;
    }

    @Override
    @Nullable
    public TileCacheRet getTile(Direction offset) {
        return null;
    }
}