
package dragonshoard.arboretum.apiculture;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import dragonshoard.arboretum.api.apiculture.hives.IHiveRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraftforge.registries.ForgeRegistries;

public class HiveConfig {
    private static final Map<IHiveRegistry.HiveType, HiveConfig> configs =
            new EnumMap<>(IHiveRegistry.HiveType.class);

    private static final Set<Integer> blacklistedDims = new HashSet<>();
    private static final Set<Integer> whitelistedDims = new HashSet<>();

    private static HiveConfig global;

    private final Set<ResourceLocation> blacklistedBiomes = new HashSet<>();

    public HiveConfig(String[] entries) {
        for (String entry : entries) {
            if (entry == null || entry.isBlank()) {
                continue;
            }

            ResourceLocation biomeId = ResourceLocation.tryParse(entry);
            if (biomeId != null && ForgeRegistries.BIOMES.containsKey(biomeId)) {
                blacklistedBiomes.add(biomeId);
                continue;
            }

        }
    }

    /**
     * Loads the blacklist entries previously read from the configuration.
     * Call this after the configuration values have been loaded.
     */
    public static void setConfigs(
            Map<IHiveRegistry.HiveType, String[]> typeEntries,
            String[] globalEntries,
            Set<Integer> blacklistedDimensions,
            Set<Integer> whitelistedDimensions) {

        configs.clear();
        for (IHiveRegistry.HiveType type : IHiveRegistry.HiveType.values()) {
            String[] entries = typeEntries.get(type);
            configs.put(type, new HiveConfig(entries == null ? new String[0] : entries));
        }

        global = new HiveConfig(globalEntries);
        blacklistedDims.clear();
        blacklistedDims.addAll(blacklistedDimensions);
        whitelistedDims.clear();
        whitelistedDims.addAll(whitelistedDimensions);
    }

    public static boolean isBlacklisted(IHiveRegistry.HiveType type, Holder<Biome> biome) {
        if (global != null && global.isBlacklisted(biome)) {
            return true;
        }

        HiveConfig config = configs.get(type);
        return config != null && config.isBlacklisted(biome);
    }

    private boolean isBlacklisted(Holder<Biome> biome) {
        if (global != null && this != global && global.isBlacklisted(biome)) {
            return true;
        }

        ResourceLocation biomeId = biome.unwrapKey()
                .map(ResourceKey::location)
                .orElse(null);

        if (biomeId != null && blacklistedBiomes.contains(biomeId)) {
            return true;
        }

        return false;
    }

    public static boolean isDimAllowed(int dimId) {
        // The blacklist takes priority over the whitelist.
        if (blacklistedDims.contains(dimId)) {
            return false;
        }

        return whitelistedDims.isEmpty() || whitelistedDims.contains(dimId);
    }

    public static void addBlacklistedDim(int dimId) {
        blacklistedDims.add(dimId);
    }

    public static void addWhitelistedDim(int dimId) {
        whitelistedDims.add(dimId);
    }
}
