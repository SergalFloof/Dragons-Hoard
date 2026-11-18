package dragonshoard.ae2.client;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** Registers client-only handlers for the optional AE2 content. */
public final class AE2Client {

    private AE2Client() {
    }

    public static void register() {
        var modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(Client::clientSetup);
        modEventBus.addListener(ClientSetup::clientSetup);
        modEventBus.addListener(ClientSetup::registerBlockRenderLayers);
        modEventBus.addListener(ClientSetup::onClientSetup);
    }
}
