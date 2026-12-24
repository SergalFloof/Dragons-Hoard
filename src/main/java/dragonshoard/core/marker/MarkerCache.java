package dragonshoard.core.marker;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import dragonshoard.api.core.BCDebugging;
import dragonshoard.api.core.BCLog;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public abstract class MarkerCache<S extends MarkerSubCache<?>> {

    public static final boolean DEBUG =
            BCDebugging.shouldDebugLog("lib.markers");

    public static final List<MarkerCache<?>> CACHES = new ArrayList<>();

    public final String name;

    private final Map<Level, S> cacheClient =
            new ConcurrentHashMap<>();

    private final Map<Level, S> cacheServer =
            new ConcurrentHashMap<>();

    private static boolean postInitialized;

    public MarkerCache(String name) {
        this.name = name;
    }

    public static synchronized void registerCache(
            MarkerCache<?> cache
    ) {
        if (postInitialized) {
            throw new IllegalStateException(
                    "Cannot register a marker cache after post initialization"
            );
        }

        if (CACHES.contains(cache)) {
            throw new IllegalArgumentException(
                    "Marker cache already registered: " + cache.name
            );
        }

        CACHES.add(cache);

        if (DEBUG) {
            BCLog.logger.info(
                    "[lib.markers] Registered cache "
                            + cache.name
                            + " with ID "
                            + (CACHES.size() - 1)
            );
        }
    }

    public static synchronized void postInit() {
        if (postInitialized) {
            return;
        }

        postInitialized = true;

        if (DEBUG) {
            BCLog.logger.info(
                    "[lib.markers] Sorted list of cache types:"
            );

            for (int i = 0; i < CACHES.size(); i++) {
                MarkerCache<?> cache = CACHES.get(i);

                BCLog.logger.info(
                        "  " + i + " = " + cache.name
                );
            }

            BCLog.logger.info(
                    "[lib.markers] Total of "
                            + CACHES.size()
                            + " cache types"
            );
        }
    }

    public static void onPlayerJoinWorld(ServerPlayer player) {
        Level level = player.level();

        for (MarkerCache<?> cache : CACHES) {
            cache.getSubCache(level).onPlayerJoinWorld(player);
        }
    }

    public static void onWorldUnload(Level level) {
        for (MarkerCache<?> cache : CACHES) {
            cache.onWorldUnloadImpl(level);
        }
    }

    private void onWorldUnloadImpl(Level level) {
        Map<Level, S> cache = level.isClientSide
                ? cacheClient
                : cacheServer;

        cache.remove(level);
    }

    protected abstract S createSubCache(Level level);

    public S getSubCache(Level level) {
        Map<Level, S> cache = level.isClientSide
                ? cacheClient
                : cacheServer;

        return cache.computeIfAbsent(
                level,
                this::createSubCache
        );
    }
}