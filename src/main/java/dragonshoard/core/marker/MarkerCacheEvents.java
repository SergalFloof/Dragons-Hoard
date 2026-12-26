package dragonshoard.core.marker;

import dragonshoard.core.marker.MarkerCache;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Keeps marker caches synchronized when players enter a world or dimension,
 * and releases per-world cache references when a level unloads.
 */
public final class MarkerCacheEvents {

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            MarkerCache.onPlayerJoinWorld(player);
        }
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(
            PlayerEvent.PlayerChangedDimensionEvent event
    ) {
        if (event.getEntity() instanceof ServerPlayer player) {
            MarkerCache.onPlayerJoinWorld(player);
        }
    }

    @SubscribeEvent
    public void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof Level level) {
            MarkerCache.onWorldUnload(level);
        }
    }
}
