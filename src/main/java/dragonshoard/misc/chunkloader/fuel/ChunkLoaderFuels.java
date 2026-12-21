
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

    private static final Map<Item, Integer> FUELS = new HashMap<>();

    private ChunkLoaderFuels() {
    }

    public static void loadFromConfig() {
        FUELS.clear();

        String configuredFuels = Configurations.CHUNKLOADER_FUELS.get();

        if (configuredFuels == null || configuredFuels.isBlank()) {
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
                    FUELS.put(item, ticks);
                }
            } catch (NumberFormatException exception) {
                LOGGER.warn("Invalid fuel duration for {}: {}", itemId, parts[1]);
            }
        }
    }

    public static int get(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }

        return FUELS.getOrDefault(stack.getItem(), 0);
    }

    public static void set(Item item, int ticks) {
        if (item == null || item == net.minecraft.world.item.Items.AIR) {
            return;
        }

        if (ticks <= 0) {
            FUELS.remove(item);
        } else {
            FUELS.put(item, ticks);
        }
    }

    public static Map<Item, Integer> getAll() {
        return Map.copyOf(FUELS);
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
