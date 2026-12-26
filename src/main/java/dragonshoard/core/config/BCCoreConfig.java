
package dragonshoard.core.config;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import dragonshoard.core.util.ConfigUtil;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.server.ServerLifecycleHooks;

public final class BCCoreConfig {

    private BCCoreConfig() {
    }

    private static final List<Consumer<EnumRestartRequirement>> reloadListeners =
            new ArrayList<>();

    public static File configFolder;
    public static FileConfigManager detailedConfigManager;

    public static boolean worldGen;
    public static boolean worldGenWaterSpring;
    public static boolean minePlayerProtected;
    public static boolean hidePower;
    public static boolean hideFluid;
    public static boolean pumpsConsumeWater;

    public static int markerMaxDistance = 64;
    public static int pumpMaxDistance;
    public static int networkUpdateRate = 10;

    public static double miningMultiplier = 1.0;
    public static int miningMaxDepth;

    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.BooleanValue COLOUR_BLIND_MODE;
    private static final ForgeConfigSpec.BooleanValue WORLD_GEN;
    private static final ForgeConfigSpec.BooleanValue WORLD_GEN_WATER_SPRING;
    private static final ForgeConfigSpec.BooleanValue MINE_PLAYER_PROTECTED;

    private static final ForgeConfigSpec.BooleanValue USE_COLOURED_LABELS;
    private static final ForgeConfigSpec.BooleanValue USE_HIGH_CONTRAST_LABELS;
    private static final ForgeConfigSpec.BooleanValue HIDE_POWER;
    private static final ForgeConfigSpec.BooleanValue HIDE_FLUID;
    private static final ForgeConfigSpec.BooleanValue GUIDE_BOOK_ENABLE_DETAIL;

    private static final ForgeConfigSpec.IntValue GUIDE_ITEM_SEARCH_LIMIT;
    private static final ForgeConfigSpec.BooleanValue USE_BUCKETS_STATIC;
    private static final ForgeConfigSpec.BooleanValue USE_BUCKETS_FLOW;
    private static final ForgeConfigSpec.BooleanValue USE_LONG_LOCALIZED_NAME;
    private static final ForgeConfigSpec.ConfigValue<String> DISPLAY_TIME_GAP;

    private static final ForgeConfigSpec.BooleanValue USE_SWAPPABLE_SPRITES;
    private static final ForgeConfigSpec.BooleanValue ENABLE_ANIMATED_SPRITES;
    private static final ForgeConfigSpec.IntValue MAX_GUIDE_SEARCH_RESULTS;

    private static final ForgeConfigSpec.ConfigValue<String> ITEM_RENDER_ROTATION;
    private static final ForgeConfigSpec.ConfigValue<String> CHUNK_LOAD_LEVEL;

    private static final ForgeConfigSpec.IntValue ITEM_LIFESPAN;
    private static final ForgeConfigSpec.BooleanValue PUMPS_CONSUME_WATER;

    private static final ForgeConfigSpec.IntValue MARKER_MAX_DISTANCE;
    private static final ForgeConfigSpec.IntValue PUMP_MAX_DISTANCE;
    private static final ForgeConfigSpec.IntValue NETWORK_UPDATE_RATE;

    private static final ForgeConfigSpec.DoubleValue MINING_MULTIPLIER;
    private static final ForgeConfigSpec.IntValue MINING_MAX_DEPTH;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("display");

        COLOUR_BLIND_MODE = builder
                .comment("Should colorblind mode be enabled?")
                .define("colorBlindMode", false);

        USE_COLOURED_LABELS = builder
                .comment("Should colors be displayed as their own or similar colors in tooltips?")
                .define("useColouredLabels", true);

        USE_HIGH_CONTRAST_LABELS = builder
                .comment("Should tooltip colors use higher-contrast colors?")
                .define("useHighContrastColouredLabels", false);

        HIDE_POWER = builder
                .comment("Should power values be hidden?")
                .define("hidePowerValues", false);

        HIDE_FLUID = builder
                .comment("Should fluid values be hidden?")
                .define("hideFluidValues", false);

        GUIDE_BOOK_ENABLE_DETAIL = builder
                .define("guideBookEnableDetail", false);

        USE_BUCKETS_STATIC = builder
                .comment("Display static fluid amounts in buckets instead of millibuckets.")
                .define("useBucketsStatic", true);

        USE_BUCKETS_FLOW = builder
                .comment("Display flowing fluid amounts in buckets per second instead of millibuckets per tick.")
                .define("useBucketsFlow", true);

        USE_LONG_LOCALIZED_NAME = builder
                .comment("Display localized strings in long or short form.")
                .define("useLongLocalizedName", true);

        DISPLAY_TIME_GAP = builder
                .comment("Display time values in ticks or seconds.")
                .define("timeGap", "seconds");

        USE_SWAPPABLE_SPRITES = builder
                .comment("Disable if texture switching causes compatibility problems.")
                .define("useSwappableSprites", true);

        ITEM_RENDER_ROTATION = builder
                .comment("Item rotation: enabled, disabled, or horizontals_only.")
                .define("itemRenderRotation", "enabled");

        builder.pop();

        builder.push("worldgen");

        WORLD_GEN = builder
                .comment("Should Dragons-Hoard generate world features?")
                .define("enable", true);

        WORLD_GEN_WATER_SPRING = builder
                .comment("Should water springs generate?")
                .define("generateWaterSprings", true);

        builder.pop();

        builder.push("performance");

        GUIDE_ITEM_SEARCH_LIMIT = builder
                .comment("Maximum number of items indexed by the guide.")
                .defineInRange("guideItemSearchLimit", 10_000, 1_500, 5_000_000);

        ENABLE_ANIMATED_SPRITES = builder
                .comment("Disable if animated sprites cause poor performance.")
                .define("enableAnimatedSprites", true);

        MAX_GUIDE_SEARCH_RESULTS = builder
                .comment("Maximum number of search results displayed in the guide.")
                .defineInRange("maxGuideSearchResults", 1200, 500, 5000);

        builder.pop();

        builder.push("general");

        MINE_PLAYER_PROTECTED = builder
                .comment("Allow miners to break blocks protected by player-specific protection.")
                .define("miningBreaksPlayerProtectedBlocks", false);

        CHUNK_LOAD_LEVEL = builder
                .comment("Chunk loading level: none, strict_tiles, self_tiles, or all_tiles.")
                .define("chunkLoadLevel", "self_tiles");

        ITEM_LIFESPAN = builder
                .comment("How long, in seconds, should dropped items stay on the ground? Vanilla is 300.")
                .defineInRange("itemLifespan", 60, 5, 600);

        PUMPS_CONSUME_WATER = builder
                .comment("Should pumps consume water? Enable for compatibility with finite-water mods.")
                .define("pumpsConsumeWater", false);

        MARKER_MAX_DISTANCE = builder
                .comment("Maximum distance, in blocks, that markers can reach.")
                .defineInRange("markerMaxDistance", 64, 16, 256);

        PUMP_MAX_DISTANCE = builder
                .comment("Maximum distance, in blocks, that pumps can reach.")
                .defineInRange("pumpMaxDistance", 64, 16, 128);

        NETWORK_UPDATE_RATE = builder
                .comment("Ticks between network update packets.")
                .defineInRange("updateFactor", 10, 1, 100);

        MINING_MULTIPLIER = builder
                .comment("Power multiplier used by mining machines.")
                .defineInRange("miningMultiplier", 1.0, 1.0, 200.0);

        MINING_MAX_DEPTH = builder
                .comment("Maximum depth miners can dig.")
                .defineInRange("miningMaxDepth", 512, 32, 4096);

        builder.pop();

        SPEC = builder.build();
    }

    /**
     * Register this config on the mod event bus during mod construction.
     */
    public static void register(IEventBus modEventBus) {
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                SPEC,
                "dragons_hoard-core.toml"
        );

        modEventBus.addListener(BCCoreConfig::onConfigEvent);

        configFolder = FMLPaths.CONFIGDIR.get()
                .resolve("dragons_hoard")
                .toFile();

        if (!configFolder.exists() && !configFolder.mkdirs()) {
            throw new IllegalStateException(
                    "Could not create Dragons-Hoard config directory: "
                            + configFolder.getAbsolutePath()
            );
        }

        BCLibConfig.guiConfigFile = new File(configFolder, "gui.json");

        detailedConfigManager = new FileConfigManager(
                "The Dragons-Hoard detailed configuration file. "
                        + "This file contains miscellaneous options that are "
                        + "not exposed in the main configuration."
        );

        detailedConfigManager.setConfigFile(
                new File(configFolder, "detailed.properties")
        );
    }

    public static void addReloadListener(
            Consumer<EnumRestartRequirement> listener
    ) {
        reloadListeners.add(listener);
    }

    private static void onConfigEvent(ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC) {
            return;
        }

        EnumRestartRequirement requirement;

        if (ServerLifecycleHooks.getCurrentServer() == null) {
            requirement = EnumRestartRequirement.GAME;
        } else {
            requirement = EnumRestartRequirement.WORLD;
        }

        reloadConfig(requirement);

        for (Consumer<EnumRestartRequirement> listener : reloadListeners) {
            listener.accept(requirement);
        }
    }

    public static void reloadConfig(EnumRestartRequirement restarted) {
        minePlayerProtected = MINE_PLAYER_PROTECTED.get();

        BCLibConfig.useColouredLabels = USE_COLOURED_LABELS.get();
        BCLibConfig.useHighContrastLabelColours = USE_HIGH_CONTRAST_LABELS.get();
        BCLibConfig.colourBlindMode = COLOUR_BLIND_MODE.get();

        hidePower = HIDE_POWER.get();
        hideFluid = HIDE_FLUID.get();

        BCLibConfig.guideShowDetail = GUIDE_BOOK_ENABLE_DETAIL.get();
        BCLibConfig.guideItemSearchLimit = GUIDE_ITEM_SEARCH_LIMIT.get();

        BCLibConfig.useBucketsStatic = USE_BUCKETS_STATIC.get();
        BCLibConfig.useBucketsFlow = USE_BUCKETS_FLOW.get();
        BCLibConfig.useLongLocalizedName = USE_LONG_LOCALIZED_NAME.get();

        BCLibConfig.itemLifespan = ITEM_LIFESPAN.get();

        pumpsConsumeWater = PUMPS_CONSUME_WATER.get();
        markerMaxDistance = MARKER_MAX_DISTANCE.get();
        pumpMaxDistance = PUMP_MAX_DISTANCE.get();
        networkUpdateRate = NETWORK_UPDATE_RATE.get();

        BCLibConfig.displayTimeGap = ConfigUtil.parseEnumForConfig(
                DISPLAY_TIME_GAP.get(),
                BCLibConfig.TimeGap.SECONDS
        );

        BCLibConfig.rotateTravelingItems = ConfigUtil.parseEnumForConfig(
                ITEM_RENDER_ROTATION.get(),
                BCLibConfig.RenderRotation.ENABLED
        );

        BCLibConfig.enableAnimatedSprites = ENABLE_ANIMATED_SPRITES.get();

        BCLibConfig.maxGuideSearchCount = MAX_GUIDE_SEARCH_RESULTS.get();

        miningMultiplier = Math.max(
                1.0,
                Math.min(200.0, MINING_MULTIPLIER.get())
        );

        miningMaxDepth = MINING_MAX_DEPTH.get();

        if (EnumRestartRequirement.WORLD.hasBeenRestarted(restarted)) {
            BCLibConfig.chunkLoadingLevel = ConfigUtil.parseEnumForConfig(
                    CHUNK_LOAD_LEVEL.get(),
                    BCLibConfig.ChunkLoaderLevel.SELF_TILES
            );
        }

        if (EnumRestartRequirement.GAME.hasBeenRestarted(restarted)) {
            worldGen = WORLD_GEN.get();
            worldGenWaterSpring = WORLD_GEN_WATER_SPRING.get();
            BCLibConfig.useSwappableSprites = USE_SWAPPABLE_SPRITES.get();
        }

        BCLibConfig.refreshConfigs();
    }
}
