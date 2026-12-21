package dragonshoard.misc.chunkloader;

import dragonshoard.config.Configurations;
import dragonshoard.misc.chunkloader.data.WorldLoaderList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

public final class ChunkLoaderQuota {

    public static final int UNLIMITED = -2;

    private ChunkLoaderQuota() {
    }

    public static int getMaxQuota(String owner, MinecraftServer server) {
        if (Owner.SERVER_OWNER_STRING.equals(owner)) {
            return UNLIMITED;
        }

        if (owner == null || Owner.getGameProfile(owner) == null) {
            return 0;
        }

        if (server != null
                && server.getPlayerList().isOp(Owner.getGameProfile(owner))) {
            return UNLIMITED;
        }
        
        if (Owner.SERVER_OWNER_STRING.equals(owner)) {
            return UNLIMITED;
        }

        int configuredQuota = Configurations.CHUNKLOADER_MAX_CHUNKS_PER_PLAYER.get();

        return configuredQuota == UNLIMITED
                ? UNLIMITED
                : Math.max(0, configuredQuota);
    }

    public static int getUsedChunks(String owner, MinecraftServer server) {
        if (owner == null || server == null) {
            return 0;
        }

        int total = 0;

        for (ServerLevel level : server.getAllLevels()) {
            total += WorldLoaderList.get(level).getUsedChunks(owner);
        }

        return total;
    }

    public static boolean canAddChunks(
            String owner,
            int additionalChunks,
            MinecraftServer server
    ) {
        if (additionalChunks <= 0) {
            return true;
        }

        int maxQuota = getMaxQuota(owner, server);

        if (maxQuota == UNLIMITED) {
            return true;
        }

        return getUsedChunks(owner, server) + additionalChunks <= maxQuota;
    }
}