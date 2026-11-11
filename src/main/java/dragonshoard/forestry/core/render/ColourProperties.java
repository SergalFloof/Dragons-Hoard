package dragonshoard.forestry.core.render;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;

import dragonshoard.forestry.core.utils.Log;

@OnlyIn(Dist.CLIENT)
public class ColourProperties implements PreparableReloadListener {
    public static final ColourProperties INSTANCE = new ColourProperties();

    private static final String DEFAULT_COLOUR = "d67fff";
    private static final String COLOUR_PROPERTIES_PATH = "/config/forestry/colour.properties";

    private final Properties defaultMappings = new Properties();
    private final Properties mappings = new Properties();

    private ColourProperties() {
    }

    public static void registerReloadListener(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(INSTANCE);
    }

    public synchronized int get(String key) {
        String value = mappings.getProperty(
            key,
            defaultMappings.getProperty(key, DEFAULT_COLOUR)
        );
        return Integer.parseInt(value, 16);
    }

    @Override
    public CompletableFuture<Void> reload(
        PreparationBarrier barrier,
        ResourceManager resourceManager,
        ProfilerFiller preparationProfiler,
        ProfilerFiller reloadProfiler,
        Executor backgroundExecutor,
        Executor gameExecutor
    ) {
        return CompletableFuture.supplyAsync(() -> {
            Properties loaded = new Properties();

            try (InputStream input =
                     ColourProperties.class.getResourceAsStream(COLOUR_PROPERTIES_PATH)) {
                if (input == null) {
                    Log.error("Failed to load colors.properties: resource not found.");
                } else {
                    loaded.load(input);
                }
            } catch (IOException e) {
                Log.error("Failed to load colors.properties.", e);
            }

            return loaded;
        }, backgroundExecutor)
            .thenCompose(barrier::wait)
            .thenAcceptAsync(loaded -> {
                synchronized (this) {
                    defaultMappings.clear();
                    defaultMappings.putAll(loaded);

                    mappings.clear();
                    mappings.putAll(loaded);
                }
            }, gameExecutor);
    }
}
