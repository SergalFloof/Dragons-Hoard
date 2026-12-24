package dragonshoard.core.cache;

import javax.annotation.Nullable;

import net.minecraft.world.level.block.entity.BlockEntity;

public final class TileCacheRet {

    @Nullable
    public final BlockEntity tile;

    public TileCacheRet(@Nullable BlockEntity tile) {
        this.tile = tile;
    }
}