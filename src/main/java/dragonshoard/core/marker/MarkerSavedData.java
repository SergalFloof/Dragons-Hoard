
package dragonshoard.core.marker;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.api.core.BCLog;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.core.BlockPos;

public abstract class MarkerSavedData<
        S extends MarkerSubCache<C>,
        C extends MarkerConnection<C>
> extends SavedData {

    protected static final boolean DEBUG_FULL =
            MarkerSubCache.DEBUG_FULL;

    protected final List<BlockPos> markerPositions =
            new ArrayList<>();

    protected final List<List<BlockPos>> markerConnections =
            new ArrayList<>();

    private final String dataName;

    private S subCache;

    public MarkerSavedData(String name) {
        super();
        this.dataName = name;
    }

    /**
     * Loads marker data from the saved level data.
     *
     * Call this from the concrete SavedData factory.
     */
    public final void load(CompoundTag nbt) {
        markerPositions.clear();
        markerConnections.clear();

        ListTag positionList =
                nbt.getList("positions", Tag.TAG_INT_ARRAY);

        for (int i = 0; i < positionList.size(); i++) {
            BlockPos pos = readPosition(positionList.get(i));

            if (pos != null) {
                markerPositions.add(pos);
            }
        }

        ListTag connectionList =
                nbt.getList("connections", Tag.TAG_LIST);

        for (int i = 0; i < connectionList.size(); i++) {
            ListTag savedConnection =
                    connectionList.getList(i);

            List<BlockPos> connection = new ArrayList<>();

            for (int j = 0; j < savedConnection.size(); j++) {
                BlockPos pos = readPosition(savedConnection.get(j));

                if (pos != null) {
                    connection.add(pos);
                }
            }

            markerConnections.add(connection);
        }

        if (DEBUG_FULL) {
            BCLog.logger.info(
                    "[lib.marker.full] Reading from NBT ("
                            + dataName + ")"
            );

            BCLog.logger.info("[lib.marker.full]  - Positions:");

            for (BlockPos pos : markerPositions) {
                BCLog.logger.info("[lib.marker.full]   - " + pos);
            }

            BCLog.logger.info("[lib.marker.full]  - Connections:");

            for (List<BlockPos> connection : markerConnections) {
                BCLog.logger.info(
                        "[lib.marker.full]   - Single Connection:"
                );

                for (BlockPos pos : connection) {
                    BCLog.logger.info(
                            "[lib.marker.full]     - " + pos
                    );
                }
            }
        }
    }

    @Override
    public CompoundTag save(CompoundTag nbt) {
        markerPositions.clear();
        markerConnections.clear();

        if (subCache == null) {
            BCLog.logger.error(
                    "[lib.marker] Cannot save marker data before its cache is assigned: "
                            + dataName
            );
            return nbt;
        }

        markerPositions.addAll(subCache.getAllMarkers());

        for (C connection : subCache.getConnections()) {
            markerConnections.add(
                    new ArrayList<>(connection.getMarkerPositions())
            );
        }

        ListTag positionList = new ListTag();

        for (BlockPos pos : markerPositions) {
            positionList.add(writePosition(pos));
        }

        nbt.put("positions", positionList);

        ListTag connectionList = new ListTag();

        for (List<BlockPos> connection : markerConnections) {
            ListTag inner = new ListTag();

            for (BlockPos pos : connection) {
                inner.add(writePosition(pos));
            }

            connectionList.add(inner);
        }

        nbt.put("connections", connectionList);

        if (DEBUG_FULL) {
            BCLog.logger.info(
                    "[lib.marker.full] Writing to NBT ("
                            + dataName + ")"
            );

            BCLog.logger.info("[lib.marker.full]  - Positions:");

            for (BlockPos pos : markerPositions) {
                BCLog.logger.info("[lib.marker.full]   - " + pos);
            }

            BCLog.logger.info("[lib.marker.full]  - Connections:");

            for (List<BlockPos> connection : markerConnections) {
                BCLog.logger.info(
                        "[lib.marker.full]   - Single Connection:"
                );

                for (BlockPos pos : connection) {
                    BCLog.logger.info(
                            "[lib.marker.full]     - " + pos
                    );
                }
            }
        }

        return nbt;
    }

    private static IntArrayTag writePosition(BlockPos pos) {
        return new IntArrayTag(new int[] {
                pos.getX(),
                pos.getY(),
                pos.getZ()
        });
    }

    private static BlockPos readPosition(Tag tag) {
        if (tag instanceof IntArrayTag array) {
            int[] values = array.getAsIntArray();

            if (values.length == 3) {
                return new BlockPos(
                        values[0],
                        values[1],
                        values[2]
                );
            }
        }

        if (tag instanceof CompoundTag compound) {
            return net.minecraft.nbt.NbtUtils.readBlockPos(compound);
        }

        return null;
    }

    public final void setCache(S subCache) {
        this.subCache = subCache;
        setDirty();
    }
}
