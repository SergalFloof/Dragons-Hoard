package dragonshoard.misc.chunkloader.data;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import dragonshoard.config.Configurations;
import dragonshoard.misc.chunkloader.ChunkLoaderQuota;
import dragonshoard.misc.chunkloader.Owner;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

public class WorldLoaderList extends SavedData {

    private static final String DATA_NAME = "dimanchor_loaders";

    private final List<Loader> loaders = new ArrayList<>();
    private final List<DelayedUnrefEntry> delayedUnrefQueue = new ArrayList<>();
    private final List<RemovedLoaderEntry> recentlyRemovedLoaders = new ArrayList<>();
    private final Map<String, Integer> numChunksByOwner = new HashMap<>();
    
    private final Map<ChunkPos, Integer> refcounts = new HashMap<>();
    private boolean initialized;

    public static final int KEEP_REMOVED_LOADER_TIME = 100;

    private WorldLoaderList() {
    }

    private static WorldLoaderList load(CompoundTag tag) {
        WorldLoaderList data = new WorldLoaderList();

        ListTag loaderList = tag.getList("loaders", Tag.TAG_COMPOUND);
        for (int i = 0; i < loaderList.size(); i++) {
            Loader loader = new Loader(loaderList.getCompound(i));
            loader.setAdded(true);
            data.loaders.add(loader);
        }

        ListTag delayedList = tag.getList("duq", Tag.TAG_COMPOUND);
        for (int i = 0; i < delayedList.size(); i++) {
            CompoundTag entry = delayedList.getCompound(i);

            data.delayedUnrefQueue.add(
                    new DelayedUnrefEntry(
                            entry.getLong("time"),
                            entry.getInt("x"),
                            entry.getInt("z")
                    )
            );
        }

        ListTag removedList = tag.getList("rrl", Tag.TAG_COMPOUND);
        for (int i = 0; i < removedList.size(); i++) {
            CompoundTag entry = removedList.getCompound(i);

            data.recentlyRemovedLoaders.add(
                    new RemovedLoaderEntry(
                            entry.getLong("max_time"),
                            new Loader(entry)
                    )
            );
        }

        return data;
    }

    public static WorldLoaderList get(ServerLevel level) {
        WorldLoaderList data = level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(
                        WorldLoaderList::new,
                        WorldLoaderList::load
                ),
                DATA_NAME
        );

        data.initialize(level);
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag loaderList = new ListTag();

        for (Loader loader : loaders) {
            loaderList.add(loader.save());
        }

        tag.put("loaders", loaderList);

        ListTag delayedList = new ListTag();

        for (DelayedUnrefEntry entry : delayedUnrefQueue) {
            CompoundTag compound = new CompoundTag();
            compound.putLong("time", entry.time);
            compound.putInt("x", entry.x);
            compound.putInt("z", entry.z);
            delayedList.add(compound);
        }

        tag.put("duq", delayedList);

        ListTag removedList = new ListTag();

        for (RemovedLoaderEntry entry : recentlyRemovedLoaders) {
            CompoundTag compound = entry.loader.save();
            compound.putLong("max_time", entry.maxTime);
            removedList.add(compound);
        }

        tag.put("rrl", removedList);

        return tag;
    }

    public List<Loader> getAllLoaders() {
        return loaders;
    }

    private static class DelayedUnrefEntry {

        private long time;
        private final int x;
        private final int z;

        private DelayedUnrefEntry(long time, int x, int z) {
            this.time = time;
            this.x = x;
            this.z = z;
        }
    }

    private static class RemovedLoaderEntry {

        private final long maxTime;
        private final Loader loader;

        private RemovedLoaderEntry(long maxTime, Loader loader) {
            this.maxTime = maxTime;
            this.loader = loader;
        }
    }
    
    private void initialize(ServerLevel level) {
        if (initialized) {
            return;
        }

        initialized = true;
        
     // Keep delayed chunk removals within a sensible window after
     // loading a world, in case its game time changed while offline.
     long minTime = level.getGameTime() - 5L;
     long maxTime = level.getGameTime() + 100L;

     for (DelayedUnrefEntry entry : delayedUnrefQueue) {
         if (entry.time < minTime) {
             entry.time = minTime;
             setDirty();
         } else if (entry.time > maxTime) {
             entry.time = maxTime;
             setDirty();
         }
     }

        for (Loader loader : loaders) {
            if (Configurations.CHUNKLOADER_REQUIRE_ONLINE.get()
                    && !Owner.SERVER_OWNER_STRING.equals(loader.getOwner())) {

                UUID ownerId = Owner.getGameProfileID(loader.getOwner());

                boolean online = ownerId != null
                        && level.getServer().getPlayerList().getPlayer(ownerId) != null;

                loader.setOnlineOK(online);

                if (!online && loader.isActive()) {
                    loader.setActive(false);
                    setDirty();
                }
            }

            if (loader.isActive()) {
                adjustChunksByOwner(
                        loader.getOwner(),
                        loader.getCoveredChunks().size()
                );

                for (ChunkPos chunk : loader.getCoveredChunks()) {
                    addChunkReference(level, chunk);
                }
            }
        }

        for (DelayedUnrefEntry entry : delayedUnrefQueue) {
            addChunkReference(level, new ChunkPos(entry.x, entry.z));
        }
    }

    private void addChunkReference(ServerLevel level, ChunkPos chunk) {
        int count = refcounts.getOrDefault(chunk, 0);

        refcounts.put(chunk, count + 1);

        if (count == 0) {
            level.setChunkForced(chunk, true);
        }
    }

    private void removeChunkReference(ServerLevel level, ChunkPos chunk) {
        Integer count = refcounts.get(chunk);

        if (count == null) {
            throw new IllegalStateException(
                    "Attempted to remove a chunk reference that does not exist: " + chunk
            );
        }

        if (count <= 1) {
            refcounts.remove(chunk);
            level.setChunkForced(chunk, false);
        } else {
            refcounts.put(chunk, count - 1);
        }
    }

    public void activateLoader(ServerLevel level, Loader loader) {
        if (loader.isActive()) {
            return;
        }

        loader.setActive(true);
        
        adjustChunksByOwner(loader.getOwner(), loader.getCoveredChunks().size());

        for (ChunkPos chunk : loader.getCoveredChunks()) {
            addChunkReference(level, chunk);
        }

        setDirty();
    }

    public void deactivateLoader(ServerLevel level, Loader loader) {
        if (!loader.isActive()) {
            return;
        }

        loader.setActive(false);
        
        adjustChunksByOwner(loader.getOwner(), -loader.getCoveredChunks().size());

        for (ChunkPos chunk : loader.getCoveredChunks()) {
            removeChunkReference(level, chunk);
        }

        setDirty();
    }

    public Set<ChunkPos> getLoadedChunks() {
        return new HashSet<>(refcounts.keySet());
    }

    public boolean isChunkLoaded(ChunkPos chunk) {
        return refcounts.containsKey(chunk);
    }

    public int getUsedChunks(String owner) {
        return numChunksByOwner.getOrDefault(owner, 0);
    }
    
    private void adjustChunksByOwner(String owner, int delta) {
        int previous = numChunksByOwner.getOrDefault(owner, 0);
        int updated = previous + delta;

        if (updated < 0) {
            throw new IllegalStateException(
                    "Owner chunk count cannot be negative: " + owner
            );
        }

        if (updated == 0) {
            numChunksByOwner.remove(owner);
        } else {
            numChunksByOwner.put(owner, updated);
        }
    }
    
    public void addLoader(ServerLevel level, Loader loader) {
        initialize(level);

        if (loader.isAdded()) {
            throw new IllegalStateException("Loader is already registered.");
        }

        if (loaders.contains(loader)) {
            throw new IllegalStateException("Loader is already in the world loader list.");
        }

        loader.setAdded(true);
        loaders.add(loader);

        if (loader.isActive()) {
            adjustChunksByOwner(
                    loader.getOwner(),
                    loader.getCoveredChunks().size()
            );

            for (ChunkPos chunk : loader.getCoveredChunks()) {
                addChunkReference(level, chunk);
            }
        }

        setDirty();
    }
    
    public void delayRemoveLoader(ServerLevel level, Loader loader) {
        initialize(level);

        if (!loader.isAdded()) {
            throw new IllegalStateException("Loader is not registered.");
        }

        loader.setAdded(false);

        long removalTime = level.getGameTime() + 20L;

        if (loader.isActive()) {
            adjustChunksByOwner(
                    loader.getOwner(),
                    -loader.getCoveredChunks().size()
            );

            // Keep the chunk references until the delayed unrefs are processed.
            for (ChunkPos chunk : loader.getCoveredChunks()) {
                delayedUnrefQueue.add(
                        new DelayedUnrefEntry(
                                removalTime,
                                chunk.x,
                                chunk.z
                        )
                );
            }
        }

        loaders.remove(loader);

        recentlyRemovedLoaders.add(
                new RemovedLoaderEntry(
                        level.getGameTime() + KEEP_REMOVED_LOADER_TIME,
                        loader
                )
        );

        setDirty();
    }
    
    public void tick(ServerLevel level) {
        initialize(level);

        long currentTime = level.getGameTime();
        
     // Periodically retry inactive loaders in case quota has become available.
        if (currentTime % 20L == 0L) {
            for (Loader loader : loaders) {
                if (!loader.isActive()) {
                    updateLoaderActiveState(level, loader);
                }
            }
        }

        var delayedIterator = delayedUnrefQueue.iterator();

        while (delayedIterator.hasNext()) {
            DelayedUnrefEntry entry = delayedIterator.next();

            if (entry.time <= currentTime) {
                removeChunkReference(
                        level,
                        new ChunkPos(entry.x, entry.z)
                );

                delayedIterator.remove();
                setDirty();
            }
        }

        var removedIterator = recentlyRemovedLoaders.iterator();

        while (removedIterator.hasNext()) {
            RemovedLoaderEntry entry = removedIterator.next();

            if (entry.maxTime < currentTime) {
                removedIterator.remove();
                setDirty();
            }
        }
    }
    
    public Loader getLoaderAt(BlockPos pos) {
        for (Loader loader : loaders) {
            if (loader.getPos().equals(pos)) {
                return loader;
            }
        }

        return null;
    }

    public Loader getRecentlyRemovedLoader(BlockPos pos) {
        var iterator = recentlyRemovedLoaders.iterator();

        while (iterator.hasNext()) {
            RemovedLoaderEntry entry = iterator.next();
            Loader loader = entry.loader;

            if (loader.getPos().equals(pos)) {
                iterator.remove();
                setDirty();
                return loader;
            }
        }

        return null;
    }
    
    public Loader getOrCreateLoaderAt(ServerLevel level, BlockPos pos) {
        Loader loader = getLoaderAt(pos);

        if (loader != null) {
            return loader;
        }

        loader = new Loader(
                pos,
                Owner.DATA_LOST_STRING,
                Collections.emptySet()
        );

        addLoader(level, loader);

        return loader;
    }
    
    public void onPlayerLogin(ServerLevel level, UUID uuid) {
        onPlayerStateChange(level, uuid, true);
    }

    public void onPlayerLogout(ServerLevel level, UUID uuid) {
        onPlayerStateChange(level, uuid, false);
    }

    private void onPlayerStateChange(
            ServerLevel level,
            UUID uuid,
            boolean online
    ) {
        for (Loader loader : loaders) {
            UUID ownerId = Owner.getGameProfileID(loader.getOwner());

            if (uuid.equals(ownerId) && loader.isOnline() != online) {
                loader.setOnlineOK(online);
                updateLoaderActiveState(level, loader);
                setDirty();
            }
        }
    }
    
    public void updateLoaderActiveState(
            ServerLevel level,
            Loader loader,
            boolean requireFuel,
            boolean requireOnline,
            int chunksUsed,
            int maxQuota
    ) {
        boolean shouldBeActive = loader.shouldBeActive(
                requireFuel,
                requireOnline,
                chunksUsed,
                maxQuota
        );

        if (shouldBeActive && !loader.isActive()) {
            activateLoader(level, loader);
        } else if (!shouldBeActive && loader.isActive()) {
            deactivateLoader(level, loader);
        }
    }
    
    public void updateLoaderActiveState(ServerLevel level, Loader loader) {
        initialize(level);

        MinecraftServer server = level.getServer();

        int chunksUsed = ChunkLoaderQuota.getUsedChunks(
                loader.getOwner(),
                server
        );

        int maxQuota = ChunkLoaderQuota.getMaxQuota(
                loader.getOwner(),
                server
        );

        boolean shouldBeActive = loader.shouldBeActive(
                Configurations.CHUNKLOADER_REQUIRE_FUEL.get(),
                Configurations.CHUNKLOADER_REQUIRE_ONLINE.get(),
                chunksUsed,
                maxQuota
        );

        if (shouldBeActive) {
            activateLoader(level, loader);
        } else {
            deactivateLoader(level, loader);
        }
    }
    
    public void updateLoaderChunks(
            ServerLevel level,
            Loader loader,
            Collection<ChunkPos> chunks
    ) {
        initialize(level);

        if (loader.isActive()) {
            deactivateLoader(level, loader);
        }

        loader.setCoveredChunks(chunks);
        setDirty();

        updateLoaderActiveState(level, loader);
    }
    
}