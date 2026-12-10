
package dragonshoard.forestry.core.config;

import com.google.common.collect.LinkedListMultimap;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import dragonshoard.forestry.apiculture.HiveConfig;
import dragonshoard.forestry.api.apiculture.hives.IHiveRegistry.HiveType;
import dragonshoard.forestry.core.fluids.Fluids;
import dragonshoard.forestry.core.utils.Log;
import dragonshoard.forestry.factory.MachineUIDs;
import dragonshoard.forestry.factory.ModuleFactory;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.modules.ModuleHelper;

@Mod.EventBusSubscriber(
        modid = Constants.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD
)
public class Config {

    public static final String CATEGORY_COMMON = "common";
    public static final String CATEGORY_FLUIDS = "fluids";
    public static final String CATEGORY_FARM = "farm";
 // Forestry module settings
    public static boolean additionalTrees = true;
    public static boolean hopeField = true;

    private static final String[] GAME_MODES = {
            "EASY", "NORMAL", "HARD", "OP"
    };

    private static final String[] ALL_STAMPS = {
            "1n", "2n", "5n", "10n", "20n", "50n", "100n"
    };

    private static final String[] DEFAULT_COLLECTORS = {
            "20n", "50n", "100n"
    };

    private static final String[] AVAILABLE_STRUCTURES = {
            "alveary3x3", "farm3x3", "farm3x4",
            "farm3x5", "farm4x4", "farm5x5"
    };

    private static final String[] EMPTY_STRINGS = new String[0];

    public static final LinkedListMultimap<String, String> hints =
            LinkedListMultimap.create();

    private static final Set<String> disabledStructures = new HashSet<>();
    private static final Set<String> disabledFluids = new HashSet<>();
    private static final Set<String> disabledBlocks = new HashSet<>();

    public static final Set<Integer> blacklistedOreDims = new HashSet<>();
    public static final Set<Integer> whitelistedOreDims = new HashSet<>();

    public static boolean isDebug = false;

    // Graphics
    public static boolean enableParticleFX = true;
    public static float hiveLightLevel = 0.4F;

    // Humus
    public static int humusDegradeDelimiter = 3;

    // Climatology
    public static int habitatformerRange = 10;
    public static float habitatformerAreaCostModifier = 0.5F;
    public static float habitatformerAreaSpeedModifier = 0.5F;

    // Genetics
    public static boolean pollinateVanillaTrees = true;
    public static int analyzerEnergyPerWork = 20320;
    public static float researchMutationBoostMultiplier = 1.5F;
    public static float maxResearchMutationBoostPercent = 5.0F;
    public static boolean alterLemon = true;

    // World generation
    public static boolean generateApatiteOre = true;
    public static boolean generateCopperOre = true;
    public static boolean generateTinOre = true;

    private static float generateBeehivesAmount = 1.0F;
    
 // Forestry hive spawn rates
    public static float waterHiveRate = 2.0F;
    public static float rockHiveRate = 2.0F;
    public static float netherHiveRate = 2.0F;
    public static float marbleHiveRate = 2.0F;

    public static boolean generateBeehivesDebug = false;
    public static boolean logHivePlacement = false;
    public static boolean enableVillagers = true;

    // Retrogen
    public static boolean doRetrogen = false;
    public static boolean forceRetrogen = false;

    // Performance
    public static boolean enableBackpackResupply = true;

    // Customization
    private static boolean craftingBronzeEnabled = true;

    // Farm
    public static int farmSize = 2;
    public static float fertilizerModifier = 1.0F;
    public static boolean squareFarms = false;

    private static boolean enableExUtilEnderLily = true;
    private static boolean enableExUtilRedOrchid = true;
    private static boolean enableMagicalCropsSupport = true;

    // Cultivation
    public static int planterExtend = 4;
    public static boolean ringFarms = true;
    public static int ringSize = 4;

    // Book
    public static boolean spawnWithBook = true;

    // Stamps
    public static boolean craftingStampsEnabled = true;
    public static final ArrayList<String> collectorStamps = new ArrayList<>();

    // Fluids
    public static boolean CapsuleFluidPickup = false;
    public static boolean nonConsumableCapsules = false;

    // GUI tabs
    public static int guiTabSpeed = 8;

    // Hints and statistics
    public static boolean enableHints = true;
    public static boolean enableEnergyStat = true;

    // Energy compatibility
    // These legacy flags remain until the old integration classes are migrated.
    public static boolean enableRF = true;
    public static boolean enableMJ = true;
    public static boolean enableTesla = true;
    public static EnergyDisplayMode energyDisplayMode = EnergyDisplayMode.RF;

    // Charcoal
    public static int charcoalAmountBase = 8;
    public static int charcoalWallCheckRange = 16;

    public static String gameMode = "EASY";

    private static final CommonConfig COMMON = new CommonConfig();
    private static final ClientConfig CLIENT = new ClientConfig();
    private static final FluidConfig FLUIDS_CONFIG = new FluidConfig();

    public static final ForgeConfigSpec COMMON_SPEC = COMMON.spec;
    public static final ForgeConfigSpec CLIENT_SPEC = CLIENT.spec;
    public static final ForgeConfigSpec FLUIDS_SPEC = FLUIDS_CONFIG.spec;

    private Config() {
    }

    /**
     * Register Forestry's configuration specifications.
     *
     * Call once from the Forestry mod constructor.
     */
    public static void registerConfigs() {
        ModLoadingContext context = ModLoadingContext.get();

        context.registerConfig(
                ModConfig.Type.COMMON,
                COMMON_SPEC,
                "forestry/common.toml"
        );

        context.registerConfig(
                ModConfig.Type.CLIENT,
                CLIENT_SPEC,
                "forestry/client.toml"
        );

        context.registerConfig(
                ModConfig.Type.COMMON,
                FLUIDS_SPEC,
                "forestry/fluids.toml"
        );
    }

    @SubscribeEvent
    public static void onConfigLoading(ModConfigEvent.Loading event) {
        applyConfig(event.getConfig());
    }

    @SubscribeEvent
    public static void onConfigReloading(ModConfigEvent.Reloading event) {
        applyConfig(event.getConfig());
    }

    private static void applyConfig(ModConfig config) {
        if (config.getSpec() == COMMON_SPEC) {
            loadCommonConfig();
        } else if (config.getSpec() == CLIENT_SPEC) {
            loadClientConfig();
        } else if (config.getSpec() == FLUIDS_SPEC) {
            loadFluidConfig();
        }
    }

    private static void loadCommonConfig() {
        gameMode = COMMON.gameMode.get();

        doRetrogen = COMMON.doRetrogen.get();
        forceRetrogen = COMMON.forceRetrogen.get();
        
     // Binnie module settings
        additionalTrees = COMMON.additionalTrees.get();
        alterLemon = COMMON.alterLemon.get();
        hopeField = COMMON.hopeField.get();

        if (forceRetrogen) {
            Log.info("Enabled force retrogen.");
            doRetrogen = true;
        } else if (doRetrogen) {
            Log.info("Enabled retrogen.");
        }

        generateBeehivesAmount = COMMON.generateBeehivesAmount.get().floatValue();
        generateBeehivesDebug = COMMON.generateBeehivesDebug.get();
        waterHiveRate = COMMON.waterHiveRate.get().floatValue();
        rockHiveRate = COMMON.rockHiveRate.get().floatValue();
        netherHiveRate = COMMON.netherHiveRate.get().floatValue();
        marbleHiveRate = COMMON.marbleHiveRate.get().floatValue();

        generateApatiteOre = COMMON.generateApatiteOre.get();
        generateCopperOre = COMMON.generateCopperOre.get();
        generateTinOre = COMMON.generateTinOre.get();

        blacklistedOreDims.clear();
        blacklistedOreDims.addAll(COMMON.dimensionBlacklist.get());

        whitelistedOreDims.clear();
        whitelistedOreDims.addAll(COMMON.dimensionWhitelist.get());

        enableVillagers = COMMON.enableVillagers.get();

        craftingBronzeEnabled = COMMON.craftingBronzeEnabled.get();
        craftingStampsEnabled = COMMON.craftingStampsEnabled.get();

        collectorStamps.clear();
        collectorStamps.addAll(COMMON.collectorStamps.get());

        pollinateVanillaTrees = COMMON.pollinateVanillaTrees.get();
        analyzerEnergyPerWork = COMMON.analyzerEnergyPerWork.get();
        researchMutationBoostMultiplier =
                COMMON.researchMutationBoostMultiplier.get().floatValue();
        maxResearchMutationBoostPercent =
                COMMON.maxResearchMutationBoostPercent.get().floatValue();

        enableBackpackResupply = COMMON.enableBackpackResupply.get();
        humusDegradeDelimiter = COMMON.humusDegradeDelimiter.get();

        farmSize = COMMON.farmSize.get();
        fertilizerModifier = COMMON.fertilizerModifier.get().floatValue();
        squareFarms = COMMON.squareFarms.get();

        enableExUtilEnderLily = COMMON.enableExUtilEnderLily.get();
        enableExUtilRedOrchid = COMMON.enableExUtilRedOrchid.get();
        enableMagicalCropsSupport = COMMON.enableMagicalCropsSupport.get();

        planterExtend = COMMON.planterExtend.get();
        ringFarms = COMMON.ringFarms.get();
        ringSize = COMMON.ringSize.get();

        CapsuleFluidPickup = COMMON.capsuleFluidPickup.get();
        nonConsumableCapsules = COMMON.nonConsumableCapsules.get();

        habitatformerRange = COMMON.habitatformerRange.get();
        habitatformerAreaCostModifier =
                COMMON.habitatformerAreaCostModifier.get().floatValue();
        habitatformerAreaSpeedModifier =
                COMMON.habitatformerAreaSpeedModifier.get().floatValue();

        charcoalAmountBase = COMMON.charcoalAmountBase.get();
        charcoalWallCheckRange = COMMON.charcoalWallCheckRange.get();

        isDebug = COMMON.debugEnabled.get();
        spawnWithBook = COMMON.spawnWithBook.get();

        enableRF = COMMON.enableRF.get();
        enableMJ = COMMON.enableMJ.get();
        enableTesla = COMMON.enableTesla.get();
        energyDisplayMode = COMMON.energyDisplayMode.get();

        disabledStructures.clear();
        disabledStructures.addAll(COMMON.disabledStructures.get());

        // Load per-hive and global biome blacklist settings.
        Map<HiveType, String[]> hiveEntries = new EnumMap<>(HiveType.class);

        for (HiveType type : HiveType.values()) {
            hiveEntries.put(
                    type,
                    COMMON.hiveBiomeBlacklists.get(type).get().toArray(EMPTY_STRINGS)
            );
        }

        HiveConfig.setConfigs(
                hiveEntries,
                COMMON.globalHiveBiomeBlacklist.get().toArray(EMPTY_STRINGS),
                blacklistedOreDims,
                whitelistedOreDims
        );

        // Keep the machine enablement map used by ModuleFactory.
        ModuleFactory.MACHINE_ENABLED.clear();

        List<? extends String> enabledMachines = COMMON.enabledMachines.get();

        for (String machineId : MachineUIDs.ALL) {
            ModuleFactory.MACHINE_ENABLED.put(
                    machineId,
                    enabledMachines.contains(machineId)
            );
        }

        // Module setup runs before Forge loads this configuration. Replace
        // the temporary dummy recipe managers before recipe registration.
        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)) {
            ModuleFactory.refreshRecipeManagersFromConfig();
        }

        loadHints();
    }

    private static void loadClientConfig() {
        enableParticleFX = CLIENT.enableParticleFX.get();
        hiveLightLevel = CLIENT.hiveLightLevel.get().floatValue();

        guiTabSpeed = CLIENT.guiTabSpeed.get();
        enableHints = CLIENT.enableHints.get();
        enableEnergyStat = CLIENT.enableEnergyStat.get();
    }

    private static void loadFluidConfig() {
        disabledFluids.clear();
        disabledBlocks.clear();

        for (Fluids fluid : Fluids.values()) {
            String tag = fluid.getTag();

            if (!FLUIDS_CONFIG.enabledFluids.get(tag).get()) {
                disabledFluids.add(tag);
            }

            if (!FLUIDS_CONFIG.enabledFluidBlocks.get(tag).get()) {
                disabledBlocks.add(tag);
            }
        }
    }

    public static boolean isStructureEnabled(String uid) {
        return !disabledStructures.contains(uid);
    }

    public static boolean isFluidEnabled(Fluids fluidDefinition) {
        return !disabledFluids.contains(fluidDefinition.getTag());
    }

    public static boolean isBlockEnabled(String tag) {
        return !disabledBlocks.contains(tag);
    }

    public static boolean isCraftingBronzeEnabled() {
        return craftingBronzeEnabled;
    }

    public static double getBeehivesAmount() {
        return generateBeehivesAmount;
    }

    public static boolean isExUtilEnderLilyEnabled() {
        return enableExUtilEnderLily;
    }

    public static boolean isExUtilRedOrchidEnabled() {
        return enableExUtilRedOrchid;
    }

    public static boolean isMagicalCropsSupportEnabled() {
        return enableMagicalCropsSupport;
    }

    public static void blacklistOreDim(int dimID) {
        blacklistedOreDims.add(dimID);
    }

    public static void whitelistOreDim(int dimID) {
        whitelistedOreDims.add(dimID);
    }

    public static boolean isValidOreDim(int dimID) {
        if (blacklistedOreDims.contains(dimID)) {
            return false;
        }

        return whitelistedOreDims.isEmpty()
                || whitelistedOreDims.contains(dimID);
    }

    private static void loadHints() {
        hints.clear();

        Properties properties = new Properties();

        try (InputStream stream =
                     Config.class.getResourceAsStream(
                             "/config/forestry/hints.properties")) {

            if (stream == null) {
                Log.error("Failed to load hints file: resource not found.");
                return;
            }

            properties.load(stream);

        } catch (IOException exception) {
            Log.error("Failed to load hints file.", exception);
            return;
        }

        for (String key : properties.stringPropertyNames()) {
            String value = properties.getProperty(key);

            if (value == null || value.isEmpty()) {
                continue;
            }

            for (String hint : value.split("[;]+")) {
                if (!hint.isEmpty()) {
                    hints.put(key, hint);
                }
            }
        }
    }

    private static class CommonConfig {

        private final ForgeConfigSpec spec;

        private final ForgeConfigSpec.ConfigValue<String> gameMode;

        private final ForgeConfigSpec.BooleanValue doRetrogen;
        private final ForgeConfigSpec.BooleanValue forceRetrogen;

        private final ForgeConfigSpec.DoubleValue generateBeehivesAmount;
        private final ForgeConfigSpec.DoubleValue waterHiveRate;
        private final ForgeConfigSpec.DoubleValue rockHiveRate;
        private final ForgeConfigSpec.DoubleValue netherHiveRate;
        private final ForgeConfigSpec.DoubleValue marbleHiveRate;
        private final ForgeConfigSpec.BooleanValue generateBeehivesDebug;

        private final ForgeConfigSpec.BooleanValue generateApatiteOre;
        private final ForgeConfigSpec.BooleanValue generateCopperOre;
        private final ForgeConfigSpec.BooleanValue generateTinOre;
        
     // Binnie module settings
        private final ForgeConfigSpec.BooleanValue additionalTrees;
        private final ForgeConfigSpec.BooleanValue alterLemon;
        private final ForgeConfigSpec.BooleanValue hopeField;

        private final ForgeConfigSpec.ConfigValue<List<? extends Integer>> dimensionBlacklist;
        private final ForgeConfigSpec.ConfigValue<List<? extends Integer>> dimensionWhitelist;

        private final ForgeConfigSpec.BooleanValue enableVillagers;

        private final ForgeConfigSpec.BooleanValue craftingBronzeEnabled;
        private final ForgeConfigSpec.BooleanValue craftingStampsEnabled;
        private final ForgeConfigSpec.ConfigValue<List<? extends String>> collectorStamps;

        private final ForgeConfigSpec.BooleanValue pollinateVanillaTrees;
        private final ForgeConfigSpec.IntValue analyzerEnergyPerWork;
        private final ForgeConfigSpec.DoubleValue researchMutationBoostMultiplier;
        private final ForgeConfigSpec.DoubleValue maxResearchMutationBoostPercent;

        private final ForgeConfigSpec.BooleanValue enableBackpackResupply;
        private final ForgeConfigSpec.IntValue humusDegradeDelimiter;

        private final ForgeConfigSpec.IntValue farmSize;
        private final ForgeConfigSpec.DoubleValue fertilizerModifier;
        private final ForgeConfigSpec.BooleanValue squareFarms;

        private final ForgeConfigSpec.BooleanValue enableExUtilEnderLily;
        private final ForgeConfigSpec.BooleanValue enableExUtilRedOrchid;
        private final ForgeConfigSpec.BooleanValue enableMagicalCropsSupport;

        private final ForgeConfigSpec.IntValue planterExtend;
        private final ForgeConfigSpec.BooleanValue ringFarms;
        private final ForgeConfigSpec.IntValue ringSize;

        private final ForgeConfigSpec.BooleanValue capsuleFluidPickup;
        private final ForgeConfigSpec.BooleanValue nonConsumableCapsules;

        private final ForgeConfigSpec.IntValue habitatformerRange;
        private final ForgeConfigSpec.DoubleValue habitatformerAreaCostModifier;
        private final ForgeConfigSpec.DoubleValue habitatformerAreaSpeedModifier;

        private final ForgeConfigSpec.IntValue charcoalAmountBase;
        private final ForgeConfigSpec.IntValue charcoalWallCheckRange;

        private final ForgeConfigSpec.BooleanValue debugEnabled;
        private final ForgeConfigSpec.BooleanValue spawnWithBook;

        private final ForgeConfigSpec.BooleanValue enableRF;
        private final ForgeConfigSpec.BooleanValue enableMJ;
        private final ForgeConfigSpec.BooleanValue enableTesla;
        private final ForgeConfigSpec.EnumValue<EnergyDisplayMode> energyDisplayMode;

        private final ForgeConfigSpec.ConfigValue<List<? extends String>> disabledStructures;
        private final ForgeConfigSpec.ConfigValue<List<? extends String>> enabledMachines;

        private final ForgeConfigSpec.ConfigValue<List<? extends String>> globalHiveBiomeBlacklist;
        private final Map<HiveType, ForgeConfigSpec.ConfigValue<List<? extends String>>> hiveBiomeBlacklists =
                new EnumMap<>(HiveType.class);

        private CommonConfig() {
            ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

            builder.push("difficulty");
            gameMode = LocalizedConfiguration.defineString(
                    builder, "difficulty", "game.mode", "EASY", GAME_MODES);
            builder.pop();

            builder.push("world");
            builder.push("generate");

            builder.push("retrogen");
            doRetrogen = LocalizedConfiguration.defineBoolean(
                    builder, "world.generate.retrogen", "normal", false);
            forceRetrogen = LocalizedConfiguration.defineBoolean(
                    builder, "world.generate.retrogen", "forced", false);
            builder.pop();

            builder.push("beehives");
            generateBeehivesAmount = LocalizedConfiguration.defineDouble(
                    builder, "world.generate.beehives", "amount",
                    1.0D, 0.0D, 10.0D);
            generateBeehivesDebug = LocalizedConfiguration.defineBoolean(
                    builder, "world.generate.beehives", "debug", false);
            waterHiveRate = builder
                    .comment("Spawn chance for water hives.")
                    .defineInRange("waterHiveRate", 2.0D, 0.0D, 10.0D);

            rockHiveRate = builder
                    .comment("Spawn chance for rock hives.")
                    .defineInRange("rockHiveRate", 2.0D, 0.0D, 10.0D);

            netherHiveRate = builder
                    .comment("Spawn chance for nether hives.")
                    .defineInRange("netherHiveRate", 2.0D, 0.0D, 10.0D);

            marbleHiveRate = builder
                    .comment("Spawn chance for marble hives.")
                    .defineInRange("marbleHiveRate", 2.0D, 0.0D, 10.0D);
            builder.pop();

            builder.push("ore");
            generateApatiteOre = LocalizedConfiguration.defineBoolean(
                    builder, "world.generate.ore", "apatite", true);
            generateCopperOre = LocalizedConfiguration.defineBoolean(
                    builder, "world.generate.ore", "copper", true);
            generateTinOre = LocalizedConfiguration.defineBoolean(
                    builder, "world.generate.ore", "tin", true);

            dimensionBlacklist = builder.defineList(
                    "dimBlacklist",
                    List.of(),
                    value -> value instanceof Integer
            );

            dimensionWhitelist = builder.defineList(
                    "dimWhitelist",
                    List.of(),
                    value -> value instanceof Integer
            );
            builder.pop();

            enableVillagers = LocalizedConfiguration.defineBoolean(
                    builder, "world.generate", "villagers", true);
            
            builder.push("village");

            hopeField = builder
                    .comment("Adds Hope Fields to village generation.")
                    .define("hopeField", true);

            builder.pop();

            builder.pop();
            builder.pop();

            builder.push("crafting");
            craftingBronzeEnabled = LocalizedConfiguration.defineBoolean(
                    builder, "crafting", "bronze", true);

            builder.push("stamps");
            craftingStampsEnabled = LocalizedConfiguration.defineBoolean(
                    builder, "crafting.stamps", "enabled", true);

            collectorStamps = LocalizedConfiguration.defineStringList(
                    builder,
                    "crafting.stamps",
                    "disabled",
                    Arrays.asList(DEFAULT_COLLECTORS),
                    ALL_STAMPS
            );
            builder.pop();
            builder.pop();

            builder.push("genetics");
            pollinateVanillaTrees = LocalizedConfiguration.defineBoolean(
                    builder, "genetics", "pollinate.vanilla.trees", true);

            analyzerEnergyPerWork = LocalizedConfiguration.defineInt(
                    builder, "genetics", "analyzerblock.energy.use",
                    20320, 0, 100000);
            alterLemon = LocalizedConfiguration.defineBoolean(
                    builder,
                    "genetics",
                    "alter.lemon",
                    true
            );

            builder.push("research.boost");
            researchMutationBoostMultiplier = LocalizedConfiguration.defineDouble(
                    builder, "genetics.research.boost",
                    "multiplier", 1.5D, 1.0D, 1000.0D);

            maxResearchMutationBoostPercent = LocalizedConfiguration.defineDouble(
                    builder, "genetics.research.boost",
                    "max.percent", 5.0D, 0.0D, 100.0D);
            builder.pop();
            builder.pop();

            builder.push("performance");
            enableBackpackResupply = LocalizedConfiguration.defineBoolean(
                    builder, "performance", "backpacks.resupply", true);
            builder.pop();

            builder.push("tweaks");

            builder.push("humus");
            humusDegradeDelimiter = LocalizedConfiguration.defineInt(
                    builder, "tweaks.humus", "degradeDelimiter",
                    3, 1, 10);
            builder.pop();

            builder.push("farms");
            farmSize = LocalizedConfiguration.defineInt(
                    builder, "tweaks.farms", "size", 2, 1, 3);
            fertilizerModifier = LocalizedConfiguration.defineDouble(
                    builder, "tweaks.farms", "fertilizer",
                    1.0D, 0.1D, 5.0D);
            squareFarms = LocalizedConfiguration.defineBoolean(
                    builder, "tweaks.farms", "square", false);
            enableExUtilEnderLily = LocalizedConfiguration.defineBoolean(
                    builder, "tweaks.farms", "enderlily", true);
            enableExUtilRedOrchid = LocalizedConfiguration.defineBoolean(
                    builder, "tweaks.farms", "redorchid", true);
            enableMagicalCropsSupport = LocalizedConfiguration.defineBoolean(
                    builder, "tweaks.farms", "magicalcrops", true);
            builder.pop();

            builder.push("cultivation");
            planterExtend = LocalizedConfiguration.defineInt(
                    builder, "tweaks.cultivation", "extend", 4, 1, 15);
            ringFarms = LocalizedConfiguration.defineBoolean(
                    builder, "tweaks.cultivation", "ring", true);
            ringSize = LocalizedConfiguration.defineInt(
                    builder, "tweaks.cultivation", "ring_size", 4, 1, 8);
            builder.pop();

            builder.push("capsule");
            capsuleFluidPickup = LocalizedConfiguration.defineBoolean(
                    builder, "tweaks.capsule", "capsulePickup", false);
            nonConsumableCapsules = LocalizedConfiguration.defineBoolean(
                    builder, "tweaks.capsule", "capsuleReuseable", false);
            builder.pop();

            builder.push("habitatformer");
            habitatformerRange = LocalizedConfiguration.defineInt(
                    builder, "tweaks.habitatformer", "range", 10, 1, 100);

            builder.push("area");
            habitatformerAreaCostModifier = LocalizedConfiguration.defineDouble(
                    builder, "tweaks.habitatformer.area",
                    "resources", 0.5D, 0.0D, 5.0D);
            habitatformerAreaSpeedModifier = LocalizedConfiguration.defineDouble(
                    builder, "tweaks.habitatformer.area",
                    "speed", 0.5D, 0.0D, 5.0D);
            builder.pop();
            builder.pop();

            builder.push("charcoal");
            charcoalAmountBase = LocalizedConfiguration.defineInt(
                    builder, "tweaks.charcoal", "amount.base", 8, 0, 63);
            charcoalWallCheckRange = LocalizedConfiguration.defineInt(
                    builder, "tweaks.charcoal", "check.range", 16, 1, 32);
            builder.pop();

            builder.push("book");
            spawnWithBook = LocalizedConfiguration.defineBoolean(
                    builder, "tweaks.book", "spawn", true);
            builder.pop();

            builder.pop();

            builder.push("structures");
            disabledStructures = LocalizedConfiguration.defineStringList(
                    builder,
                    "structures",
                    "disabled",
                    List.of(),
                    AVAILABLE_STRUCTURES
            );
            builder.pop();

            builder.push("debug");
            debugEnabled = LocalizedConfiguration.defineBoolean(
                    builder, "debug", "enabled", false);
            builder.pop();

            builder.push("power");
            builder.push("types");
            enableRF = LocalizedConfiguration.defineBoolean(
                    builder, "power.types", "rf", true);
            enableMJ = LocalizedConfiguration.defineBoolean(
                    builder, "power.types", "mj", true);
            enableTesla = LocalizedConfiguration.defineBoolean(
                    builder, "power.types", "tesla", true);
            builder.pop();

            builder.push("display");
            energyDisplayMode = LocalizedConfiguration.defineEnergyDisplayMode(
                    builder, "power.display", "mode", EnergyDisplayMode.RF);
            builder.pop();
            builder.pop();

            builder.push("machines");
            enabledMachines = LocalizedConfiguration.defineStringList(
                    builder,
                    "machines",
                    "enabled",
                    new ArrayList<>(MachineUIDs.ALL)
            );
            builder.pop();

            builder.push("hives");
            globalHiveBiomeBlacklist = LocalizedConfiguration.defineStringList(
                    builder,
                    "world.generate.hives",
                    "blacklist",
                    List.of()
            );
            
            builder.push("modules");

            builder.comment("Enables the additional Forestry tree species.");
            additionalTrees = builder.define("additionalTrees", true);

            builder.pop();

            for (HiveType type : HiveType.values()) {
                String category = "world.generate.hives." + type.getSerializedName();

                hiveBiomeBlacklists.put(
                        type,
                        LocalizedConfiguration.defineStringList(
                                builder,
                                category,
                                "blacklist",
                                List.of()
                        )
                );
            }
            builder.pop();

            spec = builder.build();
        }
    }

    private static class ClientConfig {

        private final ForgeConfigSpec spec;

        private final ForgeConfigSpec.IntValue guiTabSpeed;
        private final ForgeConfigSpec.BooleanValue enableHints;
        private final ForgeConfigSpec.BooleanValue enableEnergyStat;

        private final ForgeConfigSpec.BooleanValue enableParticleFX;
        private final ForgeConfigSpec.DoubleValue hiveLightLevel;

        private ClientConfig() {
            ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

            builder.push("gui");

            builder.push("tabs");
            guiTabSpeed = LocalizedConfiguration.defineInt(
                    builder, "tweaks.gui.tabs", "speed", 8, 1, 50);
            enableHints = LocalizedConfiguration.defineBoolean(
                    builder, "tweaks.gui.tabs", "hints", true);
            enableEnergyStat = LocalizedConfiguration.defineBoolean(
                    builder, "tweaks.gui.tabs", "energy", true);
            builder.pop();

            builder.pop();

            builder.push("performance");
            enableParticleFX = LocalizedConfiguration.defineBoolean(
                    builder, "performance", "particleFX", true);
            hiveLightLevel = LocalizedConfiguration.defineDouble(
                    builder, "performance", "hiveLightLevel",
                    0.4D, 0.0D, 1.0D);
            builder.pop();

            spec = builder.build();
        }
    }

    private static class FluidConfig {

        private final ForgeConfigSpec spec;

        private final Map<String, ForgeConfigSpec.BooleanValue> enabledFluids =
                new java.util.HashMap<>();

        private final Map<String, ForgeConfigSpec.BooleanValue> enabledFluidBlocks =
                new java.util.HashMap<>();

        private FluidConfig() {
            ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

            builder.push("fluids");

            builder.push("enableFluid");

            for (Fluids fluid : Fluids.values()) {
                String tag = fluid.getTag();

                enabledFluids.put(
                        tag,
                        LocalizedConfiguration.defineBoolean(
                                builder,
                                "fluids.enableFluid",
                                tag,
                                true
                        )
                );
            }

            builder.pop();

            builder.push("enableFluidBlock");

            for (Fluids fluid : Fluids.values()) {
                String tag = fluid.getTag();

                enabledFluidBlocks.put(
                        tag,
                        LocalizedConfiguration.defineBoolean(
                                builder,
                                "fluids.enableFluidBlock",
                                tag,
                                true
                        )
                );
            }

            builder.pop();
            builder.pop();

            spec = builder.build();
        }
    }
}
