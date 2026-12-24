
package dragonshoard.core.marker;

import java.util.List;

import com.google.common.collect.ImmutableList;

import dragonshoard.core.client.BuildCraftLaserManager;
import dragonshoard.core.client.render.laser.LaserData_BC8.LaserType;
import dragonshoard.core.config.BCCoreConfig;
import dragonshoard.core.network.MessageMarker;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class PathSubCache extends MarkerSubCache<PathConnection> {

    public PathSubCache(Level level) {
        super(
                level,
                MarkerCache.CACHES.indexOf(PathCache.INSTANCE)
        );

        if (level instanceof ServerLevel serverLevel) {
            PathSavedData data =
                    serverLevel.getDataStorage().computeIfAbsent(
                            nbt -> {
                                PathSavedData loaded = new PathSavedData();
                                loaded.load(nbt);
                                return loaded;
                            },
                            PathSavedData::new,
                            PathSavedData.NAME
                    );

            data.loadInto(this);
        }
    }

    @Override
    public boolean tryConnect(BlockPos from, BlockPos to) {
        PathConnection conFrom = getConnection(from);
        PathConnection conTo = getConnection(to);

        if (conFrom == null) {
            if (conTo == null) {
                return PathConnection.tryCreateConnection(
                        this,
                        from,
                        to
                );
            }

            return conTo.addMarker(from, to);
        }

        if (conTo == null) {
            return conFrom.addMarker(from, to);
        }

        return conFrom.mergeWith(conTo, from, to);
    }

    @Override
    public boolean canConnect(BlockPos from, BlockPos to) {
        PathConnection conFrom = getConnection(from);
        PathConnection conTo = getConnection(to);

        if (conFrom == null) {
            if (conTo == null) {
                return true;
            }

            return conTo.canAddMarker(from, to);
        }

        if (conTo == null) {
            return conFrom.canAddMarker(from, to);
        }

        return conFrom.canMergeWith(conTo, from, to);
    }

    @Override
    public ImmutableList<BlockPos> getValidConnections(BlockPos from) {
        ImmutableList.Builder<BlockPos> list =
                ImmutableList.builder();

        int maxLengthSquared =
                BCCoreConfig.markerMaxDistance
                        * BCCoreConfig.markerMaxDistance;

        for (BlockPos pos : getAllMarkers()) {
            if (pos.equals(from)) {
                continue;
            }

            if (pos.distSqr(from) > maxLengthSquared) {
                continue;
            }

            if (canConnect(from, pos) || canConnect(pos, from)) {
                list.add(pos);
            }
        }

        return list.build();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public LaserType getPossibleLaserType() {
        return BuildCraftLaserManager.MARKER_PATH_POSSIBLE;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    protected boolean handleMessage(MessageMarker message) {
        if (!message.connection) {
            return false;
        }

        List<BlockPos> positions = message.positions;

        if (message.add) {
            for (BlockPos pos : positions) {
                PathConnection existing = getConnection(pos);
                destroyConnection(existing);
            }

            PathConnection connection =
                    new PathConnection(this, positions);

            addConnection(connection);

        } else {
            for (BlockPos pos : positions) {
                PathConnection existing = getConnection(pos);

                if (existing != null) {
                    existing.removeMarker(pos);
                    refreshConnection(existing);
                }
            }
        }

        return false;
    }
}
