package dragonshoard.misc.chunkloader.event;

import java.util.UUID;

import dragonshoard.config.Configurations;
import dragonshoard.misc.chunkloader.data.WorldLoaderList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ChunkLoaderEvents {

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!Configurations.CHUNKLOADER_REQUIRE_ONLINE.get()) {
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        updatePlayerState(player, true);
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!Configurations.CHUNKLOADER_REQUIRE_ONLINE.get()) {
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        updatePlayerState(player, false);
    }

    private void updatePlayerState(ServerPlayer player, boolean online) {
        UUID uuid = player.getUUID();

        for (ServerLevel level : player.server.getAllLevels()) {
            WorldLoaderList loaders = WorldLoaderList.get(level);

            if (online) {
                loaders.onPlayerLogin(level, uuid);
            } else {
                loaders.onPlayerLogout(level, uuid);
            }
        }
    }
    
    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        if (!(event.level instanceof ServerLevel level)) {
            return;
        }

        WorldLoaderList.get(level).tick(level);
    }
}