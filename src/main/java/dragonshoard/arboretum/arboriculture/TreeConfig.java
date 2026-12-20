
package dragonshoard.arboretum.arboriculture;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import net.minecraftforge.registries.ForgeRegistries;

public class TreeConfig {

    private static final Map<String, TreeConfig> configs = new HashMap<>();

    private static final TreeConfig GLOBAL =
            new TreeConfig("global", 1.0F);

    private final String treeName;

    private final Set<ResourceLocation> blacklistedDimensions =
            new HashSet<>();

    private final Set<ResourceLocation> whitelistedDimensions =
            new HashSet<>();

    private final Set<TagKey<Biome>> blacklistedBiomeTags =
            new HashSet<>();

    private final Set<ResourceLocation> blacklistedBiomes =
            new HashSet<>();

    private float spawnRarity;

    private TreeConfig(String treeName, float defaultRarity) {
        this.treeName = treeName;
        this.spawnRarity = defaultRarity;
    }

    /**
     * Clears all registered tree configuration.
     */
    public static void clearConfigs() {
        configs.clear();

        GLOBAL.blacklistedDimensions.clear();
        GLOBAL.whitelistedDimensions.clear();
        GLOBAL.blacklistedBiomeTags.clear();
        GLOBAL.blacklistedBiomes.clear();

        GLOBAL.spawnRarity = 1.0F;
    }

    /**
     * Configures the global tree settings.
     */
    public static void configureGlobal(
            String[] blacklistedDimensions,
            String[] whitelistedDimensions,
            String[] blacklistedBiomeTypes,
            String[] blacklistedBiomes,
            float spawnRarity) {

        configure(
                GLOBAL,
                blacklistedDimensions,
                whitelistedDimensions,
                blacklistedBiomeTypes,
                blacklistedBiomes,
                spawnRarity
        );
    }

    /**
     * Configures the global tree settings using legacy vanilla dimension IDs.
     */
    public static void configureGlobal(
            int[] blacklistedDimensions,
            int[] whitelistedDimensions,
            String[] blacklistedBiomeTypes,
            String[] blacklistedBiomes,
            float spawnRarity) {

        configureGlobal(
                convertLegacyDimensions(blacklistedDimensions),
                convertLegacyDimensions(whitelistedDimensions),
                blacklistedBiomeTypes,
                blacklistedBiomes,
                spawnRarity
        );
    }

    /**
     * Configures an individual tree species.
     */
    public static void configureTree(
            String treeUID,
            float defaultRarity,
            String[] blacklistedDimensions,
            String[] whitelistedDimensions,
            String[] blacklistedBiomeTypes,
            String[] blacklistedBiomes,
            float spawnRarity) {

        TreeConfig config = new TreeConfig(treeUID, defaultRarity);

        configure(
                config,
                blacklistedDimensions,
                whitelistedDimensions,
                blacklistedBiomeTypes,
                blacklistedBiomes,
                spawnRarity
        );

        configs.put(treeUID, config);
    }

    /**
     * Configures an individual tree species using legacy vanilla dimension IDs.
     */
    public static void configureTree(
            String treeUID,
            float defaultRarity,
            int[] blacklistedDimensions,
            int[] whitelistedDimensions,
            String[] blacklistedBiomeTypes,
            String[] blacklistedBiomes,
            float spawnRarity) {

        configureTree(
                treeUID,
                defaultRarity,
                convertLegacyDimensions(blacklistedDimensions),
                convertLegacyDimensions(whitelistedDimensions),
                blacklistedBiomeTypes,
                blacklistedBiomes,
                spawnRarity
        );
    }

    private static void configure(
            TreeConfig config,
            String[] blacklistedDimensions,
            String[] whitelistedDimensions,
            String[] blacklistedBiomeTypes,
            String[] blacklistedBiomes,
            float spawnRarity) {

        config.blacklistedDimensions.clear();
        config.whitelistedDimensions.clear();
        config.blacklistedBiomeTags.clear();
        config.blacklistedBiomes.clear();

        for (String dimensionName : blacklistedDimensions) {
            ResourceLocation dimension =
                    ResourceLocation.tryParse(dimensionName);

            if (dimension != null) {
                config.blacklistedDimensions.add(dimension);
            }
        }

        for (String dimensionName : whitelistedDimensions) {
            ResourceLocation dimension =
                    ResourceLocation.tryParse(dimensionName);

            if (dimension != null) {
                config.whitelistedDimensions.add(dimension);
            }
        }

        for (String typeName : blacklistedBiomeTypes) {
            ResourceLocation tagLocation = ResourceLocation.tryParse(
                    "forge:is_" + typeName.toLowerCase(Locale.ROOT)
            );

            if (tagLocation != null) {
                config.blacklistedBiomeTags.add(
                        TagKey.create(Registries.BIOME, tagLocation)
                );
            }
        }

        for (String biomeName : blacklistedBiomes) {
            ResourceLocation biomeId =
                    ResourceLocation.tryParse(biomeName);

            if (biomeId != null
                    && ForgeRegistries.BIOMES.containsKey(biomeId)) {
                config.blacklistedBiomes.add(biomeId);
            }
        }

        config.spawnRarity = Math.max(
                0.0F,
                Math.min(1.0F, spawnRarity)
        );
    }

    /**
     * Converts legacy vanilla dimension IDs to registry locations.
     *
     *  0 = Overworld
     * -1 = Nether
     *  1 = End
     *
     * Custom dimensions must use their ResourceLocation instead.
     */
    private static String[] convertLegacyDimensions(int[] dimensions) {
        String[] result = new String[dimensions.length];

        for (int i = 0; i < dimensions.length; i++) {
            result[i] = switch (dimensions[i]) {
                case 0 -> Level.OVERWORLD.location().toString();
                case -1 -> Level.NETHER.location().toString();
                case 1 -> Level.END.location().toString();
                default -> null;
            };
        }

        return java.util.Arrays.stream(result)
                .filter(java.util.Objects::nonNull)
                .toArray(String[]::new);
    }

    public static void blacklistTreeDim(
            @Nullable String treeUID,
            ResourceLocation dimension) {

        TreeConfig config = getConfig(treeUID);

        config.blacklistedDimensions.add(dimension);
    }

    public static void whitelistTreeDim(
            @Nullable String treeUID,
            ResourceLocation dimension) {

        TreeConfig config = getConfig(treeUID);

        config.whitelistedDimensions.add(dimension);
    }

    /**
     * Legacy overloads for vanilla dimension IDs.
     */
    public static void blacklistTreeDim(
            @Nullable String treeUID,
            int dimension) {

        ResourceLocation location = convertLegacyDimension(dimension);

        if (location != null) {
            blacklistTreeDim(treeUID, location);
        }
    }

    public static void whitelistTreeDim(
            @Nullable String treeUID,
            int dimension) {

        ResourceLocation location = convertLegacyDimension(dimension);

        if (location != null) {
            whitelistTreeDim(treeUID, location);
        }
    }

    @Nullable
    private static ResourceLocation convertLegacyDimension(int dimension) {
        return switch (dimension) {
            case 0 -> Level.OVERWORLD.location();
            case -1 -> Level.NETHER.location();
            case 1 -> Level.END.location();
            default -> null;
        };
    }

    private static TreeConfig getConfig(@Nullable String treeUID) {
        if (treeUID == null) {
            return GLOBAL;
        }

        return configs.getOrDefault(treeUID, GLOBAL);
    }

    public static boolean isValidDimension(
            @Nullable String treeUID,
            ResourceLocation dimension) {

        return getConfig(treeUID).isValidDimension(dimension);
    }

    private boolean isValidDimension(ResourceLocation dimension) {
        if (blacklistedDimensions.contains(dimension)) {
            return false;
        }

        return whitelistedDimensions.isEmpty()
                || whitelistedDimensions.contains(dimension);
    }

    public static boolean isValidBiome(
            @Nullable String treeUID,
            Biome biome) {

        return getConfig(treeUID).isValidBiome(biome);
    }

    private boolean isValidBiome(Biome biome) {
        ResourceLocation biomeId = ForgeRegistries.BIOMES.getKey(biome);

        if (biomeId != null && blacklistedBiomes.contains(biomeId)) {
            return false;
        }

        if (biomeId != null) {
            ResourceKey<Biome> biomeKey =
                    ResourceKey.create(Registries.BIOME, biomeId);

            Holder<Biome> biomeHolder =
                    ForgeRegistries.BIOMES.getHolder(biomeKey).orElse(null);

            if (biomeHolder != null) {
                return blacklistedBiomeTags.stream()
                        .noneMatch(biomeHolder::is);
            }
        }

        return true;
    }

    public static float getSpawnRarity(@Nullable String treeUID) {
        return getConfig(treeUID).spawnRarity;
    }
}
