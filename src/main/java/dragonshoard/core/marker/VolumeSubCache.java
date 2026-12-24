package dragonshoard.core.marker;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.google.common.collect.ImmutableList;

import dragonshoard.core.client.BuildCraftLaserManager;
import dragonshoard.core.client.render.laser.LaserData_BC8.LaserType;
import dragonshoard.core.config.BCCoreConfig;
import dragonshoard.core.network.MessageMarker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class VolumeSubCache extends MarkerSubCache<VolumeConnection> {

    public VolumeSubCache(Level level) {
        super(
                level,
                MarkerCache.CACHES.indexOf(VolumeCache.INSTANCE)
        );

        if (level instanceof ServerLevel serverLevel) {
            VolumeSavedData data =
                    serverLevel.getDataStorage().computeIfAbsent(
                            nbt -> {
                                VolumeSavedData loaded =
                                        new VolumeSavedData();
                                loaded.load(nbt);
                                return loaded;
                            },
                            VolumeSavedData::new,
                            VolumeSavedData.NAME
                    );

            data.loadInto(this);
        }
    }

    @Override
    public boolean tryConnect(BlockPos from, BlockPos to) {
        VolumeConnection fromConnection = getConnection(from);
        VolumeConnection toConnection = getConnection(to);

        if (fromConnection == null) {
            if (toConnection == null) {
                return VolumeConnection.tryCreateConnection(
                        this,
                        from,
                        to
                );
            }

            return toConnection.addMarker(from);
        }

        if (toConnection == null) {
            return fromConnection.addMarker(to);
        }

        return fromConnection.mergeWith(toConnection);
    }

    @Override
    public boolean canConnect(BlockPos from, BlockPos to) {
        VolumeConnection fromConnection = getConnection(from);
        VolumeConnection toConnection = getConnection(to);

        if (fromConnection == null) {
            if (toConnection == null) {
                return VolumeConnection.canCreateConnection(
                        this,
                        from,
                        to
                );
            }

            return toConnection.canAddMarker(from);
        }

        if (toConnection == null) {
            return fromConnection.canAddMarker(to);
        }

        return fromConnection.canMergeWith(toConnection);
    }

    @Override
    public ImmutableList<BlockPos> getValidConnections(BlockPos from) {
        VolumeConnection existing = getConnection(from);

        Set<Direction.Axis> taken =
                EnumSet.noneOf(Direction.Axis.class);

        if (existing != null) {
            taken.addAll(existing.getConnectedAxis());
        }

        ImmutableList.Builder<BlockPos> valids =
                ImmutableList.builder();

        for (Direction face : Direction.values()) {
            if (taken.contains(face.getAxis())) {
                continue;
            }

            for (int i = 1; i <= BCCoreConfig.markerMaxDistance; i++) {
                BlockPos toTry = from.relative(face, i);

                if (hasLoadedOrUnloadedMarker(toTry)) {
                    if (!canConnect(from, toTry)) {
                        break;
                    }

                    valids.add(toTry);
                    break;
                }
            }
        }

        return valids.build();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public LaserType getPossibleLaserType() {
        return BuildCraftLaserManager.MARKER_VOLUME_POSSIBLE;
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
                VolumeConnection existing = getConnection(pos);
                destroyConnection(existing);
            }

            VolumeConnection connection =
                    new VolumeConnection(this, positions);

            addConnection(connection);

        } else {
            for (BlockPos pos : positions) {
                VolumeConnection existing = getConnection(pos);

                if (existing != null) {
                    existing.removeMarker(pos);
                    refreshConnection(existing);
                }
            }
        }

        return false;
    }
}