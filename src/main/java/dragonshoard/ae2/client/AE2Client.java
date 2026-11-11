package dragonshoard.ae2.client;

import net.minecraftforge.eventbus.api.IEventBus;

/** Registers client-only handlers for the optional AE2 content. */
public final class AE2Client {

    private AE2Client() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(Client::clientSetup);
        modEventBus.addListener(ClientSetup::clientSetup);
        modEventBus.addListener(ClientSetup::registerBlockRenderLayers);
        modEventBus.addListener(ClientSetup::onClientSetup);
    }
}
