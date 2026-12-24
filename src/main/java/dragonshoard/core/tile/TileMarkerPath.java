package dragonshoard.core.tile;

import java.util.List;

import dragonshoard.api.core.IPathProvider;
import dragonshoard.core.marker.PathCache;
import dragonshoard.core.marker.PathConnection;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileMarkerPath extends TileMarker<PathConnection>
        implements IPathProvider {

    public TileMarkerPath(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);
    }

    @Override
    public List<BlockPos> getPath() {
        PathConnection connection = getCurrentConnection();

        if (connection == null) {
            return List.of();
        }

        return connection.getMarkerPositions();
    }

    @Override
    public void removeFromWorld() {
        Level level = getLevel();

        if (level == null || level.isClientSide) {
            return;
        }

        for (BlockPos pos : getPath()) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    public PathCache getCache() {
        return PathCache.INSTANCE;
    }

    @Override
    public boolean isActiveForRender() {
        return getCurrentConnection() != null;
    }

    public void reverseDirection() {
        if (getLevel() == null || getLevel().isClientSide) {
            return;
        }

        PathConnection connection = getCurrentConnection();

        if (connection != null) {
            connection.reverseDirection();
        }
    }
}