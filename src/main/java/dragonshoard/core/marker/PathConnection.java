package dragonshoard.core.marker;

import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

import com.google.common.collect.ImmutableList;

import dragonshoard.core.util.VecUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class PathConnection extends MarkerConnection<PathConnection> {

    private static final double RENDER_SCALE = 1.0D / 16.05D;
    private static final Vec3 VEC_HALF = new Vec3(0.5D, 0.5D, 0.5D);

    private final Deque<BlockPos> positions = new LinkedList<>();
    private boolean loop = false;

    public static boolean tryCreateConnection(
            PathSubCache subCache,
            BlockPos from,
            BlockPos to
    ) {
        PathConnection connection = new PathConnection(subCache);
        connection.positions.add(from);
        connection.positions.add(to);
        subCache.addConnection(connection);
        return true;
    }

    public PathConnection(MarkerSubCache<PathConnection> subCache) {
        super(subCache);
    }

    public PathConnection(
            PathSubCache subCache,
            List<BlockPos> positions
    ) {
        super(subCache);

        for (BlockPos pos : positions) {
            if (pos.equals(this.positions.peekFirst())) {
                loop = true;
                break;
            }

            this.positions.addLast(pos);
        }
    }

    @Override
    public void removeMarker(BlockPos pos) {
        if (positions.isEmpty()) {
            return;
        }

        if (positions.getFirst().equals(pos)) {
            positions.removeFirst();
            loop = false;

            if (positions.size() < 2) {
                positions.clear();
            }

            subCache.refreshConnection(this);

        } else if (positions.getLast().equals(pos)) {
            positions.removeLast();
            loop = false;

            if (positions.size() < 2) {
                positions.clear();
            }

            subCache.refreshConnection(this);

        } else if (positions.contains(pos)) {
            List<BlockPos> first = new ArrayList<>();
            List<BlockPos> second = new ArrayList<>();

            boolean reached = false;

            for (BlockPos position : positions) {
                if (position.equals(pos)) {
                    reached = true;
                } else if (reached) {
                    second.add(position);
                } else {
                    first.add(position);
                }
            }

            loop = false;

            PathConnection connectionA = new PathConnection(subCache);
            PathConnection connectionB = new PathConnection(subCache);

            connectionA.positions.addAll(first);
            connectionB.positions.addAll(second);

            positions.clear();

            subCache.destroyConnection(this);
            subCache.addConnection(connectionA);
            subCache.addConnection(connectionB);
        }
    }

    public boolean addMarker(BlockPos from, BlockPos toAdd) {
        if (loop || positions.isEmpty()) {
            return false;
        }

        boolean contains = positions.contains(toAdd);

        if (positions.getFirst().equals(from)) {
            if (positions.getLast().equals(toAdd)) {
                loop = true;
            } else if (!contains) {
                positions.addFirst(toAdd);
            } else {
                return false;
            }

            subCache.refreshConnection(this);
            return true;

        } else if (positions.getLast().equals(from)) {
            if (positions.getFirst().equals(toAdd)) {
                loop = true;
                subCache.refreshConnection(this);
                return true;
            } else if (!contains) {
                positions.addLast(toAdd);
            } else {
                return false;
            }

            subCache.refreshConnection(this);
            return true;
        }

        return false;
    }

    public boolean canAddMarker(BlockPos from, BlockPos toAdd) {
        if (loop || positions.isEmpty()) {
            return false;
        }

        boolean contains = positions.contains(toAdd);

        if (positions.getFirst().equals(from)) {
            return !contains || positions.getLast().equals(toAdd);
        }

        if (positions.getLast().equals(from)) {
            return !contains || positions.getLast().equals(toAdd);
        }

        return false;
    }

    public boolean mergeWith(
            PathConnection connection,
            BlockPos from,
            BlockPos to
    ) {
        if (loop || connection.loop) {
            return false;
        }

        if (connection == this) {
            if (positions.size() <= 2) {
                return false;
            }

            if (positions.getFirst().equals(to)
                    && positions.getLast().equals(from)) {
                loop = true;
                subCache.refreshConnection(this);
                return true;
            }

            return false;
        }

        if (positions.getLast().equals(from)
                && connection.positions.getFirst().equals(to)) {
            subCache.destroyConnection(connection);
            positions.addAll(connection.positions);
            subCache.refreshConnection(this);
            return true;
        }

        return false;
    }

    public boolean canMergeWith(
            PathConnection connection,
            BlockPos from,
            BlockPos to
    ) {
        if (loop || connection.loop) {
            return false;
        }

        if (connection == this) {
            return positions.size() > 2
                    && positions.getFirst().equals(to)
                    && positions.getLast().equals(from);
        }

        return positions.getLast().equals(from)
                && connection.positions.getFirst().equals(to);
    }

    @Override
    public ImmutableList<BlockPos> getMarkerPositions() {
        if (loop && !positions.isEmpty()) {
            ImmutableList.Builder<BlockPos> list =
                    ImmutableList.builder();

            list.addAll(positions);
            list.add(positions.getFirst());

            return list.build();
        }

        return ImmutableList.copyOf(positions);
    }

    public void reverseDirection() {
        Deque<BlockPos> reversed = new LinkedList<>();

        while (!positions.isEmpty()) {
            reversed.addFirst(positions.removeFirst());
        }

        positions.addAll(reversed);
        subCache.refreshConnection(this);
    }

    /*
     * Rendering is intentionally left for the renderer migration.
     * The old LaserRenderer_BC8 class is not present in the target tree.
     */

    @OnlyIn(Dist.CLIENT)
    private static void renderLaser(Vec3 from, Vec3 to) {
        Vec3 first = offset(from, to);
        Vec3 second = offset(to, from);

        // Reconnect this to the migrated laser renderer.
    }

    @OnlyIn(Dist.CLIENT)
    private static Vec3 offset(Vec3 from, Vec3 to) {
        Vec3 direction = to.subtract(from).normalize();
        return from.add(VecUtil.scale(direction, 0.125D));
    }

    @Override
    public void renderInWorld() {
        // Rendered through RenderMarkerPath.
    }
}