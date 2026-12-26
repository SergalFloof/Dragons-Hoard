package dragonshoard.core.chunkload;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import dragonshoard.api.core.BCLog;
import dragonshoard.core.config.BCLibConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.world.ForgeChunkManager;

public final class ChunkLoaderManager {
    private static final String MOD_ID = "dragons_hoard";

    private static final Map<ServerLevel, Map<BlockPos, Set<ChunkPos>>> LOADED_CHUNKS =
            new HashMap<>();

    private ChunkLoaderManager() {
    }

    public static <T extends BlockEntity & IChunkLoadingTile> void loadChunksForTile(T tile) {
        if (!canLoadFor(tile)) {
            releaseChunksFor(tile);
            return;
        }

        updateChunksFor(tile);
    }

    public static <T extends BlockEntity & IChunkLoadingTile> void releaseChunksFor(T tile) {
        Level level = tile.getLevel();

        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        BlockPos owner = tile.getBlockPos();

        Map<BlockPos, Set<ChunkPos>> levelChunks = LOADED_CHUNKS.get(serverLevel);
        Set<ChunkPos> previousChunks =
                levelChunks == null ? null : levelChunks.remove(owner);

        if (previousChunks != null) {
            for (ChunkPos chunk : previousChunks) {
                ForgeChunkManager.forceChunk(
                        serverLevel, MOD_ID, owner,
                        chunk.x, chunk.z, false, false
                );
            }
        }

        if (levelChunks != null && levelChunks.isEmpty()) {
            LOADED_CHUNKS.remove(serverLevel);
        }
    }

    private static <T extends BlockEntity & IChunkLoadingTile> void updateChunksFor(T tile) {
        Level level = tile.getLevel();

        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        BlockPos owner = tile.getBlockPos();
        Set<ChunkPos> chunks = getChunksToLoad(tile);

        Map<BlockPos, Set<ChunkPos>> levelChunks =
                LOADED_CHUNKS.computeIfAbsent(serverLevel, ignored -> new HashMap<>());

        Set<ChunkPos> previousChunks =
                levelChunks.computeIfAbsent(owner, ignored -> new HashSet<>());

        for (ChunkPos previous : new HashSet<>(previousChunks)) {
            if (!chunks.contains(previous)) {
                ForgeChunkManager.forceChunk(
                        serverLevel, MOD_ID, owner,
                        previous.x, previous.z, false, false
                );
                previousChunks.remove(previous);
            }
        }

        for (ChunkPos chunk : chunks) {
            if (previousChunks.add(chunk)) {
                boolean success = ForgeChunkManager.forceChunk(
                        serverLevel, MOD_ID, owner,
                        chunk.x, chunk.z, true, false
                );

                if (!success) {
                    previousChunks.remove(chunk);
                    BCLog.logger.warn(
                            "[lib.chunkloading] Failed to chunkload "
                                    + tile.getClass().getName()
                                    + " at " + owner
                                    + " for chunk " + chunk
                    );
                }
            }
        }
    }

    public static <T extends BlockEntity & IChunkLoadingTile> Set<ChunkPos> getChunksToLoad(T tile) {
        Set<ChunkPos> chunks = tile.getChunksToLoad();
        Set<ChunkPos> result = chunks == null
                ? new HashSet<>()
                : new HashSet<>(chunks);

        result.add(new ChunkPos(tile.getBlockPos()));
        return result;
    }

    public static void validateTickets(
            ServerLevel level,
            ForgeChunkManager.TicketHelper ticketHelper
    ) {
        for (Map.Entry<BlockPos, com.mojang.datafixers.util.Pair<
                it.unimi.dsi.fastutil.longs.LongSet,
                it.unimi.dsi.fastutil.longs.LongSet>> entry
                : ticketHelper.getBlockTickets().entrySet()) {

            BlockPos owner = entry.getKey();
            BlockEntity tile = level.getBlockEntity(owner);

            if (!(tile instanceof IChunkLoadingTile chunkLoadingTile)
                    || !canLoadFor(chunkLoadingTile)) {
                ticketHelper.removeAllTickets(owner);
                continue;
            }

            Set<Long> requiredChunks = new HashSet<>();
            for (ChunkPos chunk : getChunksToLoad(
                    (BlockEntity & IChunkLoadingTile) tile)) {
                requiredChunks.add(chunk.toLong());
            }

            var ticketSets = entry.getValue();

            for (long chunk : ticketSets.getFirst().toLongArray()) {
                if (!requiredChunks.contains(chunk)) {
                    ticketHelper.removeTicket(owner, chunk, false);
                }
            }

            for (long chunk : ticketSets.getSecond().toLongArray()) {
                if (!requiredChunks.contains(chunk)) {
                    ticketHelper.removeTicket(owner, chunk, true);
                }
            }
        }
    }

    private static boolean canLoadFor(IChunkLoadingTile tile) {
        return BCLibConfig.chunkLoadingLevel.canLoad(tile.getLoadType());
    }
}