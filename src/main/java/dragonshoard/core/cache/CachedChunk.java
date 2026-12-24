package dragonshoard.core.cache;

import java.lang.ref.WeakReference;

import dragonshoard.core.util.ChunkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

public class CachedChunk implements IChunkCache {

    private final BlockEntity tile;
    private WeakReference<LevelChunk> cachedChunk;

    public CachedChunk(BlockEntity tile) {
        this.tile = tile;
    }

    public void invalidate() {
        cachedChunk = null;
    }

    @Override
    public LevelChunk getChunk(BlockPos pos) {
        if (tile.isRemoved()) {
            cachedChunk = null;
            return null;
        }

        BlockPos tilePos = tile.getBlockPos();

        if ((pos.getX() >> 4) != (tilePos.getX() >> 4)
                || (pos.getZ() >> 4) != (tilePos.getZ() >> 4)) {
            return null;
        }

        if (cachedChunk != null) {
            LevelChunk chunk = cachedChunk.get();
            Level level = tile.getLevel();

            if (chunk != null && level != null
                    && level.hasChunkAt(tilePos)) {
                return chunk;
            }

            cachedChunk = null;
        }

        Level level = tile.getLevel();

        if (level == null) {
            cachedChunk = null;
            return null;
        }

        LevelChunk chunk = ChunkUtil.getChunk(level, pos, true);

        if (chunk != null && chunk.getLevel() == level) {
            cachedChunk = new WeakReference<>(chunk);
            return chunk;
        }

        return null;
    }
}