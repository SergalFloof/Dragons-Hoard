
package dragonshoard.misc.chunkloader.client;

import dragonshoard.misc.chunkloader.menu.ChunkLoaderMenus;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterMenuScreensEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = "dragons_hoard",
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class ChunkLoaderClientEvents {

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(
                ChunkLoaderMenus.CHUNK_LOADER.get(),
                ChunkLoaderScreen::new
        );
    }

    private ChunkLoaderClientEvents() {
    }
}
