package dragonshoard.core.cache;

import java.lang.ref.WeakReference;
import java.util.EnumMap;
import java.util.Map;

import javax.annotation.Nullable;

import dragonshoard.core.tile.TileBC_Neptune;
import dragonshoard.core.util.ChunkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.entity.BlockEntity;



public class NeighbourTileCache implements ITileCache {
    private final BlockEntity tile;
    private BlockPos lastSeenTilePos;

    private final Map<Direction, WeakReference<BlockEntity>> cachedTiles =
            new EnumMap<>(Direction.class);

    public NeighbourTileCache(BlockEntity tile) {
        this.tile = tile;
    }

    @Override
    public void invalidate() {
        cachedTiles.clear();
    }

    @Override
    @Nullable
    public TileCacheRet getTile(BlockPos pos) {
        if (!canUseCache()) {
            return null;
        }

        Direction direction = getDirectDirection(lastSeenTilePos, pos);
        if (direction == null) {
            return null;
        }

        return getTile(direction);
    }

    @Override
    @Nullable
    public TileCacheRet getTile(Direction offset) {
        if (!canUseCache()) {
            return null;
        }

        return getTileAtOffset(offset);
    }

    private boolean canUseCache() {
        Level level = tile.getLevel();

        if (tile.isRemoved() || level == null) {
            return false;
        }

        BlockPos tilePos = tile.getBlockPos();

        if (!tilePos.equals(lastSeenTilePos)) {
            lastSeenTilePos = tilePos.immutable();
            cachedTiles.clear();
        }

        if (!level.hasChunkAt(lastSeenTilePos)) {
            cachedTiles.clear();
            return false;
        }

        return true;
    }

    @Nullable
    private TileCacheRet getTileAtOffset(Direction offset) {
        Level level = tile.getLevel();
        if (level == null) {
            return null;
        }

        WeakReference<BlockEntity> reference = cachedTiles.get(offset);

        if (reference != null) {
            BlockEntity cachedTile = reference.get();

            if (cachedTile == null || cachedTile.isRemoved()) {
                cachedTiles.remove(offset);
            } else {
                BlockPos offsetPos = lastSeenTilePos.relative(offset);

                if (!level.hasChunkAt(offsetPos)) {
                    cachedTiles.remove(offset);
                } else {
                    return new TileCacheRet(cachedTile);
                }
            }
        }

        BlockPos offsetPos = lastSeenTilePos.relative(offset);

        LevelChunk chunk;
        if (tile instanceof TileBC_Neptune tileBC) {
            chunk = tileBC.getChunk(offsetPos);
        } else {
            chunk = ChunkUtil.getChunk(level, offsetPos, true);
        }

        if (chunk == null) {
            return null;
        }

        BlockState state = chunk.getBlockState(offsetPos);

        if (!state.hasBlockEntity()) {
            return new TileCacheRet(null);
        }

        BlockEntity offsetTile = level.getBlockEntity(offsetPos);

        if (offsetTile != null) {
            cachedTiles.put(offset, new WeakReference<>(offsetTile));
        }

        return new TileCacheRet(offsetTile);
    }

    @Nullable
    private static Direction getDirectDirection(BlockPos from, BlockPos to) {
        int dx = to.getX() - from.getX();
        int dy = to.getY() - from.getY();
        int dz = to.getZ() - from.getZ();

        if (dx != 0 && (dy != 0 || dz != 0)) {
            return null;
        }
        if (dy != 0 && dz != 0) {
            return null;
        }

        if (dx > 0) return Direction.EAST;
        if (dx < 0) return Direction.WEST;
        if (dy > 0) return Direction.UP;
        if (dy < 0) return Direction.DOWN;
        if (dz > 0) return Direction.SOUTH;
        if (dz < 0) return Direction.NORTH;

        return null;
    }
}