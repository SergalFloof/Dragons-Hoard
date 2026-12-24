
package dragonshoard.core.marker;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import com.google.common.collect.ImmutableList;

import dragonshoard.api.core.BCDebugging;
import dragonshoard.api.core.BCLog;
import dragonshoard.core.client.render.laser.LaserData_BC8;
import dragonshoard.core.network.MessageManager;
import dragonshoard.core.network.MessageMarker;
import dragonshoard.core.tile.TileMarker;



import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public abstract class MarkerSubCache<C extends MarkerConnection<C>> {

    public static final boolean DEBUG_FULL =
            BCDebugging.shouldDebugComplex("lib.marker.full");

    public final int cacheId;
    public final boolean isServer;

    private final Level level;

    private final Map<BlockPos, C> posToConnection =
            new ConcurrentHashMap<>();

    private final Map<C, Set<BlockPos>> connectionToPos =
            new ConcurrentHashMap<>();

    private final Map<BlockPos, Optional<TileMarker<C>>> tileCache =
            new ConcurrentHashMap<>();

    public MarkerSubCache(Level level, int cacheId) {
        this.level = level;
        this.cacheId = cacheId;
        this.isServer = !level.isClientSide;
    }

    public void onPlayerJoinWorld(ServerPlayer player) {
        if (!isServer) {
            return;
        }

        if (!tileCache.isEmpty()) {
            MessageMarker message = new MessageMarker();
            message.add = true;
            message.connection = false;
            message.cacheId = cacheId;
            message.positions.addAll(tileCache.keySet());

            MessageManager.sendTo(message, player);
        }

        for (MarkerConnection<C> connection : connectionToPos.keySet()) {
            MessageMarker message = new MessageMarker();
            message.add = true;
            message.connection = true;
            message.cacheId = cacheId;
            message.positions.addAll(connection.getMarkerPositions());

            MessageManager.sendTo(message, player);
        }
    }

    public boolean hasLoadedOrUnloadedMarker(BlockPos pos) {
        return tileCache.containsKey(pos);
    }

    @Nullable
    public TileMarker<C> getMarker(BlockPos pos) {
        Optional<TileMarker<C>> marker = tileCache.get(pos);

        return marker == null ? null : marker.orElse(null);
    }

    public void loadMarker(
            BlockPos pos,
            @Nullable TileMarker<C> marker
    ) {
        boolean alreadyKnown = tileCache.containsKey(pos);

        tileCache.put(pos, Optional.ofNullable(marker));

        if (DEBUG_FULL) {
            BCLog.logger.info(
                    "[lib.marker.full] Set a marker at "
                            + pos + " as " + marker
            );
        }

        if (isServer && !alreadyKnown) {
            MessageMarker message = new MessageMarker();
            message.add = true;
            message.connection = false;
            message.multiple = false;
            message.cacheId = cacheId;
            message.count = 1;
            message.positions.add(pos);

            sendToDimension(message);
        }
    }

    public void unloadMarker(BlockPos pos) {
        loadMarker(pos, null);
    }

    public void removeMarker(BlockPos pos) {
        if (DEBUG_FULL) {
            BCLog.logger.info(
                    "[lib.marker.full] Removed a marker at " + pos
            );
        }

        tileCache.remove(pos);

        C connection = getConnection(pos);

        if (connection != null) {
            connection.removeMarker(pos);
            refreshConnection(connection);
        }

        if (isServer) {
            MessageMarker message = new MessageMarker();
            message.add = false;
            message.connection = false;
            message.multiple = false;
            message.cacheId = cacheId;
            message.count = 1;
            message.positions.add(pos);

            sendToDimension(message);
        }
    }

    public ImmutableList<BlockPos> getAllMarkers() {
        return ImmutableList.copyOf(tileCache.keySet());
    }

    @Nullable
    public C getConnection(BlockPos pos) {
        return posToConnection.get(pos);
    }

    public void destroyConnection(@Nullable C connection) {
        if (connection == null) {
            return;
        }

        Set<BlockPos> positions = connectionToPos.remove(connection);

        if (positions != null) {
            deinitConnection(positions);
        }

        if (DEBUG_FULL) {
            validateAllConnections();
        }
    }

    public void addConnection(C connection) {
        Set<BlockPos> positions =
                new HashSet<>(connection.getMarkerPositions());

        initConnection(connection, positions);

        if (DEBUG_FULL) {
            validateAllConnections();
        }
    }

    public void refreshConnection(C connection) {
        Set<BlockPos> previous = connectionToPos.get(connection);

        if (DEBUG_FULL) {
            BCLog.logger.info(
                    "[lib.marker.full] Refreshing a connection"
            );
            BCLog.logger.info(
                    "[lib.marker.full]    - Old = " + previous
            );
            BCLog.logger.info(
                    "[lib.marker.full]    - New = "
                            + connection.getMarkerPositions()
            );
        }

        if (previous == null) {
            addConnection(connection);
        } else {
            Set<BlockPos> current =
                    new HashSet<>(connection.getMarkerPositions());

            Set<BlockPos> invalid = new HashSet<>(previous);
            invalid.removeAll(current);

            deinitConnection(invalid);
            initConnection(connection, current);

            if (current.isEmpty()) {
                connectionToPos.remove(connection);
            }
        }

        if (DEBUG_FULL) {
            validateAllConnections();
        }
    }

    private void validateAllConnections() {
        String logStart = "[lib.marker.full][" + cacheId + "]";

        Set<C> visitedConnections = new HashSet<>();
        Set<BlockPos> visitedPositions = new HashSet<>();

        for (Map.Entry<C, Set<BlockPos>> entry
                : connectionToPos.entrySet()) {

            C connection = entry.getKey();
            Set<BlockPos> positions = entry.getValue();

            Set<BlockPos> actual =
                    new HashSet<>(connection.getMarkerPositions());

            if (!positions.equals(actual)) {
                BCLog.logger.warn(logStart + " Positions differed!");

                List<BlockPos> allPositions = new ArrayList<>();
                allPositions.addAll(positions);
                allPositions.addAll(actual);

                for (BlockPos pos : allPositions) {
                    String state = "(";
                    state += positions.contains(pos) ? "R" : "_";
                    state += actual.contains(pos) ? "S" : "_";

                    BCLog.logger.warn(
                            logStart + "  - " + pos + " " + state + ")"
                    );
                }
            }

            for (BlockPos pos : positions) {
                if (visitedPositions.contains(pos)) {
                    BCLog.logger.warn(
                            logStart + " Duplicate block positions!"
                                    + pos + " - " + connection
                    );
                }

                visitedPositions.add(pos);
            }

            visitedConnections.add(connection);
        }

        for (Map.Entry<BlockPos, C> entry : posToConnection.entrySet()) {
            C connection = entry.getValue();
            BlockPos pos = entry.getKey();

            if (!visitedConnections.contains(connection)) {
                BCLog.logger.warn(
                        logStart + " Unknown connection "
                                + connection + "(" + pos + ")"
                );
            }

            if (!visitedPositions.contains(pos)) {
                BCLog.logger.warn(
                        logStart + " Unknown Position "
                                + pos + " (" + connection + ")"
                );
            }
        }
    }

    private void deinitConnection(Set<BlockPos> positions) {
        if (DEBUG_FULL) {
            BCLog.logger.info(
                    "[lib.marker.full] Tearing down all connections in "
                            + positions
            );
        }

        for (BlockPos pos : positions) {
            posToConnection.remove(pos);
        }

        if (isServer && !positions.isEmpty()) {
            MessageMarker message = new MessageMarker();
            message.add = false;
            message.connection = true;
            message.cacheId = cacheId;
            message.positions.addAll(positions);
            message.count = message.positions.size();
            message.multiple = message.count > 1;

            sendToDimension(message);
        }
    }

    private void initConnection(
            C connection,
            Set<BlockPos> positions
    ) {
        if (DEBUG_FULL) {
            BCLog.logger.info(
                    "[lib.marker.full] Setting up a connection with "
                            + positions
            );
        }

        if (positions.size() < 2) {
            connectionToPos.remove(connection);

            for (BlockPos pos : positions) {
                posToConnection.remove(pos);
            }

            return;
        }

        connectionToPos.put(connection, positions);

        for (BlockPos pos : positions) {
            posToConnection.put(pos, connection);
        }

        if (isServer && !positions.isEmpty()) {
            MessageMarker message = new MessageMarker();
            message.add = true;
            message.connection = true;
            message.cacheId = cacheId;
            message.positions.addAll(connection.getMarkerPositions());
            message.count = message.positions.size();
            message.multiple = message.count > 1;

            sendToDimension(message);
        }
    }

    public ImmutableList<C> getConnections() {
        return ImmutableList.copyOf(connectionToPos.keySet());
    }

    private void sendToDimension(MessageMarker message) {
        if (!isServer) {
            return;
        }

        MinecraftServer server = level.getServer();

        if (server == null) {
            return;
        }

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.level().dimension().equals(level.dimension())) {
                MessageManager.sendTo(message, player);
            }
        }
    }

    public abstract boolean tryConnect(
            BlockPos first,
            BlockPos second
    );

    public abstract boolean canConnect(
            BlockPos first,
            BlockPos second
    );

    public abstract ImmutableList<BlockPos> getValidConnections(
            BlockPos pos
    );

    @OnlyIn(Dist.CLIENT)
    public abstract LaserData_BC8.LaserType getPossibleLaserType();

    @OnlyIn(Dist.CLIENT)
    public final void handleMessageMain(MessageMarker message) {
        if (handleMessage(message)) {
            return;
        }

        if (!message.connection) {
            List<BlockPos> positions = message.positions;

            if (message.add) {
                for (BlockPos pos : positions) {
                    if (!hasLoadedOrUnloadedMarker(pos)) {
                        loadMarker(pos, null);
                    }
                }
            } else {
                for (BlockPos pos : positions) {
                    removeMarker(pos);
                }
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    protected abstract boolean handleMessage(MessageMarker message);
}
