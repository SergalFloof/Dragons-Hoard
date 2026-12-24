package dragonshoard.core.network.cache;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

import dragonshoard.api.core.BCLog;
import net.minecraft.world.item.ItemStack;

public final class BuildCraftObjectCaches {

    public static final NetworkedItemStackCache CACHE_ITEMS =
            new NetworkedItemStackCache();

    public static final NetworkedFluidStackCache CACHE_FLUIDS =
            new NetworkedFluidStackCache();

    static final List<NetworkedObjectCache<?>> CACHES =
            new ArrayList<>();

    private static boolean defaultsRegistered;
    private static boolean sorted;

    private BuildCraftObjectCaches() {
    }

    public static synchronized void registerCache(
            NetworkedObjectCache<?> cache
    ) {
        if (sorted) {
            throw new IllegalStateException(
                    "Cannot register an object cache after cache sorting"
            );
        }

        if (CACHES.contains(cache)) {
            throw new IllegalArgumentException(
                    "Object cache is already registered: "
                            + cache.getCacheName()
            );
        }

        CACHES.add(cache);
    }

    public static int storeItemStack(ItemStack stack) {
        return CACHE_ITEMS.server().store(stack);
    }

    public static int getItemStackId(ItemStack stack) {
        return CACHE_ITEMS.server().getId(stack);
    }

    public static Supplier<ItemStack> retrieveItemStack(int id) {
        return CACHE_ITEMS.client().retrieve(id);
    }

    public static synchronized void fmlPreInit() {
        if (defaultsRegistered) {
            return;
        }

        registerCache(CACHE_ITEMS);
        registerCache(CACHE_FLUIDS);

        defaultsRegistered = true;
    }

    public static synchronized void fmlPostInit() {
        if (sorted) {
            return;
        }

        fmlPreInit();

        CACHES.sort(
                Comparator.comparing(
                        NetworkedObjectCache::getCacheName
                )
        );

        sorted = true;

        if (NetworkedObjectCache.DEBUG_LOG) {
            BCLog.logger.info(
                    "[lib.net.cache] Sorted list of networked object caches:"
            );

            for (int i = 0; i < CACHES.size(); i++) {
                NetworkedObjectCache<?> cache = CACHES.get(i);

                BCLog.logger.info(
                        "  " + i + " = " + cache.getCacheName()
                );
            }

            BCLog.logger.info(
                    "[lib.net.cache] Total of "
                            + CACHES.size()
                            + " caches"
            );
        }
    }

    public static void onClientTick() {
        for (NetworkedObjectCache<?> cache : CACHES) {
            cache.onClientWorldTick();
        }
    }

    public static void onClientJoinServer() {
        for (NetworkedObjectCache<?> cache : CACHES) {
            cache.onClientJoinServer();
        }
    }
}