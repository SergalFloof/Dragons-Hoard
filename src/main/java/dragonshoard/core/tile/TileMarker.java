package dragonshoard.core.tile;

import java.util.List;

import dragonshoard.api.tiles.IDebuggable;
import dragonshoard.core.marker.MarkerCache;
import dragonshoard.core.marker.MarkerConnection;
import dragonshoard.core.marker.MarkerSubCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileMarker<C extends MarkerConnection<C>>
        extends TileBC_Neptune
        implements IDebuggable {
	
	protected TileMarker(
	        BlockEntityType<?> type,
	        BlockPos pos,
	        BlockState state
	) {
	    super(type, pos, state);
	}

    public abstract MarkerCache<? extends MarkerSubCache<C>> getCache();

    public MarkerSubCache<C> getLocalCache() {
        Level level = getLevel();

        if (level == null) {
            throw new IllegalStateException(
                    "Cannot access marker cache before the tile has a level"
            );
        }

        return getCache().getSubCache(level);
    }

    public abstract boolean isActiveForRender();

    public C getCurrentConnection() {
        return getLocalCache().getConnection(getBlockPos());
    }

    @Override
    public void onLoad() {
        super.onLoad();

        if (level != null) {
            getLocalCache().loadMarker(getBlockPos(), this);
        }
    }

    @Override
    public void onChunkUnloaded() {
        if (level != null) {
            getLocalCache().unloadMarker(getBlockPos());
        }

        super.onChunkUnloaded();
    }

    @Override
    public void setRemoved() {
        if (level != null) {
            getLocalCache().removeMarker(getBlockPos());
        }

        super.setRemoved();
    }

    protected void disconnectFromOthers() {
        C currentConnection = getCurrentConnection();

        if (currentConnection != null) {
            currentConnection.removeMarker(getBlockPos());
        }
    }

    @Override
    public void getDebugInfo(
            List<String> left,
            List<String> right,
            Direction side
    ) {
        BlockPos pos = getBlockPos();
        C current = getCurrentConnection();
        MarkerSubCache<C> cache = getLocalCache();

        left.add("Exists = " + (cache.getMarker(pos) == this ? 1 : 0));

        if (current == null) {
            left.add("Connection = null");
        } else {
            left.add("Connection:");
            current.getDebugInfo(pos, left);
        }
    }
}