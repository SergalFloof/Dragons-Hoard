
package dragonshoard.forestry.storage.proxy;

import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.eventbus.api.IEventBus;

import dragonshoard.forestry.storage.models.ModelLoaderCrate;

@SuppressWarnings("unused")
public class ProxyCratesClient extends ProxyCrates {

    public static void registerGeometryLoader(IEventBus modEventBus) {
        modEventBus.addListener(ProxyCratesClient::registerGeometryLoaders);
    }

    private static void registerGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register("crate", ModelLoaderCrate.INSTANCE);
    }

    @Override
    public void registerCrateModel() {
        // Geometry loader registration happens on the mod event bus.
    }
}
