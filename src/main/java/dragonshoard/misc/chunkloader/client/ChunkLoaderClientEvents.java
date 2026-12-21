
package dragonshoard.misc.chunkloader.client;

import dragonshoard.misc.chunkloader.menu.ChunkLoaderMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(
        modid = "dragons_hoard",
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class ChunkLoaderClientEvents {

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() ->
                MenuScreens.register(
                        ChunkLoaderMenus.CHUNK_LOADER.get(),
                        ChunkLoaderScreen::new
                )
        );
    }

    private ChunkLoaderClientEvents() {
    }
}
