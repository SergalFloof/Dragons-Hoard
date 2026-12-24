
package dragonshoard.core.marker;

import java.util.Collection;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import dragonshoard.core.config.BCCoreConfig;
import dragonshoard.core.util.PositionUtil;
import dragonshoard.core.util.data.Box;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class VolumeConnection extends MarkerConnection<VolumeConnection> {

    private final Set<BlockPos> makeup = new HashSet<>();
    private final Box box = new Box();

    public static boolean tryCreateConnection(
            VolumeSubCache subCache,
            BlockPos from,
            BlockPos to
    ) {
        if (!canCreateConnection(subCache, from, to)) {
            return false;
        }

        VolumeConnection connection = new VolumeConnection(subCache);

        connection.makeup.add(from);
        connection.makeup.add(to);
        connection.createBox();

        subCache.addConnection(connection);

        return true;
    }

    public static boolean canCreateConnection(
            VolumeSubCache subCache,
            BlockPos from,
            BlockPos to
    ) {
        Direction directOffset =
                PositionUtil.getDirectFacingOffset(from, to);

        if (directOffset == null) {
            return false;
        }

        for (int i = 1; i <= BCCoreConfig.markerMaxDistance; i++) {
            BlockPos offset = from.relative(directOffset, i);

            if (offset.equals(to)) {
                return true;
            }

            if (subCache.hasLoadedOrUnloadedMarker(offset)) {
                return false;
            }
        }

        return false;
    }

    public VolumeConnection(VolumeSubCache subCache) {
        super(subCache);
    }

    public VolumeConnection(
            VolumeSubCache subCache,
            Collection<BlockPos> positions
    ) {
        super(subCache);

        makeup.addAll(positions);
        createBox();
    }

    @Override
    public void removeMarker(BlockPos pos) {
        makeup.remove(pos);

        if (makeup.size() < 2) {
            // This connection will be removed by the sub-cache.
            makeup.clear();
        }

        createBox();
    }

    public boolean addMarker(BlockPos pos) {
        if (!canAddMarker(pos)) {
            return false;
        }

        makeup.add(pos);
        createBox();

        subCache.refreshConnection(this);

        return true;
    }

    public boolean canAddMarker(BlockPos to) {
        Set<Direction.Axis> taken = getConnectedAxis();

        for (BlockPos from : makeup) {
            Direction direct =
                    PositionUtil.getDirectFacingOffset(from, to);

            if (direct != null && !taken.contains(direct.getAxis())) {
                return true;
            }
        }

        return !makeup.contains(to) && box.isCorner(to);
    }

    public boolean mergeWith(VolumeConnection other) {
        if (!canMergeWith(other)) {
            return false;
        }

        makeup.addAll(other.makeup);
        other.makeup.clear();

        createBox();

        subCache.refreshConnection(other);
        subCache.refreshConnection(this);

        return true;
    }

    public boolean canMergeWith(VolumeConnection other) {
        EnumSet<Direction.Axis> us = getConnectedAxis();
        EnumSet<Direction.Axis> them = other.getConnectedAxis();

        if (us.size() != 1 || them.size() != 1) {
            return false;
        }

        if (us.equals(them)) {
            return false;
        }

        Set<Direction.Axis> blacklisted = EnumSet.copyOf(us);
        blacklisted.addAll(them);

        for (BlockPos from : makeup) {
            for (BlockPos to : other.makeup) {
                Direction offset =
                        PositionUtil.getDirectFacingOffset(from, to);

                if (offset != null
                        && !blacklisted.contains(offset.getAxis())) {
                    return true;
                }
            }
        }

        return false;
    }

    public EnumSet<Direction.Axis> getConnectedAxis() {
        EnumSet<Direction.Axis> taken =
                EnumSet.noneOf(Direction.Axis.class);

        for (BlockPos a : getMarkerPositions()) {
            for (BlockPos b : getMarkerPositions()) {
                Direction offset =
                        PositionUtil.getDirectFacingOffset(a, b);

                if (offset != null) {
                    taken.add(offset.getAxis());
                }
            }
        }

        return taken;
    }

    @Override
    public Collection<BlockPos> getMarkerPositions() {
        return makeup;
    }

    private void createBox() {
        box.reset();

        for (BlockPos pos : makeup) {
            box.extendToEncompass(pos);
        }
    }

    public Box getBox() {
        return new Box(box.min(), box.max());
    }

    /*
     * Rendering
     *
     * The old LaserBoxRenderer call used a legacy rendering entry point.
     * The migrated renderer requires an active BufferBuilder, so rendering
     * must be connected through the modern render event pipeline.
     */

    @Override
    @OnlyIn(Dist.CLIENT)
    public void renderInWorld() {
        // Rendered through the migrated marker rendering pipeline.
    }
}
