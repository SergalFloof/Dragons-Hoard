
package dragonshoard.arboretum.core.multiblock;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Generic multiblock world tick handler.
 *
 * Register this handler on the Forge event bus on both the client
 * and server sides.
 */
public class MultiblockServerTickHandler {

    @SubscribeEvent
    public void onWorldTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            MultiblockRegistry.tickStart(event.level);
        }
    }
}
