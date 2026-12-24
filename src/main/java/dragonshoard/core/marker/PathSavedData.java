package dragonshoard.core.marker;

import java.util.List;

import net.minecraft.core.BlockPos;

public class PathSavedData extends MarkerSavedData<PathSubCache, PathConnection> {

    public static final String NAME = "buildcraft_marker_path";

    public PathSavedData(String name) {
        super(name);
    }

    public PathSavedData() {
        this(NAME);
    }

    public void loadInto(PathSubCache subCache) {
        setCache(subCache);

        for (BlockPos pos : markerPositions) {
            subCache.loadMarker(pos, null);
        }

        for (List<BlockPos> connection : markerConnections) {
            subCache.addConnection(
                    new PathConnection(subCache, connection)
            );
        }
    }
}