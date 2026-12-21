
package dragonshoard.misc.chunkloader.fuel;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import dragonshoard.config.Configurations;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.registries.ForgeRegistries;

public final class ChunkLoaderFuels {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static volatile Map<Item, Integer> FUELS = Map.of();

    private ChunkLoaderFuels() {
    }

    public static synchronized void loadFromConfig() {
        Map<Item, Integer> loadedFuels = new HashMap<>();

        String configuredFuels = Configurations.CHUNKLOADER_FUELS.get();

        if (configuredFuels == null || configuredFuels.isBlank()) {
            FUELS = Map.of();
            return;
        }

        for (String entry : configuredFuels.split(",")) {
            String[] parts = entry.trim().split("=", 2);

            if (parts.length != 2) {
                LOGGER.warn("Invalid chunk loader fuel entry: {}", entry);
                continue;
            }

            ResourceLocation itemId = ResourceLocation.tryParse(parts[0].trim());

            if (itemId == null) {
                LOGGER.warn("Invalid chunk loader fuel item ID: {}", parts[0]);
                continue;
            }

            Item item = ForgeRegistries.ITEMS.getValue(itemId);

            if (item == null || item == net.minecraft.world.item.Items.AIR) {
                LOGGER.warn("Unknown chunk loader fuel item: {}", itemId);
                continue;
            }

            try {
                int ticks = Integer.parseInt(parts[1].trim());

                if (ticks > 0) {
                    loadedFuels.put(item, ticks);
                }
            } catch (NumberFormatException exception) {
                LOGGER.warn("Invalid fuel duration for {}: {}", itemId, parts[1]);
            }
        }

        FUELS = Map.copyOf(loadedFuels);
    }

    public static int get(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }

        return FUELS.getOrDefault(stack.getItem(), 0);
    }

    public static synchronized void set(Item item, int ticks) {
        if (item == null || item == net.minecraft.world.item.Items.AIR) {
            return;
        }

        Map<Item, Integer> updatedFuels = new HashMap<>(FUELS);

        if (ticks <= 0) {
            updatedFuels.remove(item);
        } else {
            updatedFuels.put(item, ticks);
        }

        FUELS = Map.copyOf(updatedFuels);
    }

    public static Map<Item, Integer> getAll() {
        return FUELS;
    }
    
    public static void onConfigEvent(ModConfigEvent event) {
        if (event.getConfig().getSpec() != Configurations.SPEC) {
            return;
        }

        if (event instanceof ModConfigEvent.Loading
                || event instanceof ModConfigEvent.Reloading) {
            loadFromConfig();
        }
    }
}
