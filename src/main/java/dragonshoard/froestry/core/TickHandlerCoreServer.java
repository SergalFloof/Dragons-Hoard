
package forestry.core;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import forestry.core.config.Config;
import forestry.modules.ModuleManager;

public class TickHandlerCoreServer {

    @SubscribeEvent
    public void onWorldTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(event.level instanceof ServerLevel level)) {
            return;
        }

        if (!Config.enableBackpackResupply) {
            return;
        }

        for (Player player : level.players()) {
            for (IResupplyHandler handler : ModuleManager.resupplyHandlers) {
                handler.resupply(player);
            }
        }
    }
}
