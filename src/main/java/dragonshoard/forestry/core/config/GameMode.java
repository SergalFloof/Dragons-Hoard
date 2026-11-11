
package dragonshoard.forestry.core.config;

import java.util.HashMap;
import java.util.Map;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

import dragonshoard.forestry.api.core.IGameMode;
import dragonshoard.forestry.core.utils.Log;

public class GameMode implements IGameMode {

    private static final String[] GAME_MODES = {
            "EASY", "NORMAL", "HARD", "OP"
    };

    private static final float ENERGY_DEMAND_MODIFIER = 1.0F;
    private static final float FUEL_MODIFIER = 1.0F;

    private static final int FARM_FERTILIZER_MODIFIER = 4;

    private static final int RECIPE_FERTILIZER_OUTPUT_APATITE = 8;
    private static final int RECIPE_FERTILIZER_OUTPUT_ASH = 16;
    private static final int RECIPE_COMPOST_OUTPUT_WHEAT = 4;
    private static final int RECIPE_COMPOST_OUTPUT_ASH = 1;

    private static final int RECIPE_HUMUS_OUTPUT_FERTILIZER = 8;
    private static final int RECIPE_HUMUS_OUTPUT_COMPOST = 8;

    private static final int RECIPE_BOG_EARTH_OUTPUT_BUCKET = 6;
    private static final int RECIPE_BOG_EARTH_OUTPUT_CANS = 8;

    private static final int RECIPE_CAN_OUTPUT = 12;
    private static final int RECIPE_CAPSULE_OUTPUT = 4;
    private static final int RECIPE_REFRACTORY_OUTPUT = 4;

    private static final int FERMENTATION_DURATION_FERTILIZER = 200;
    private static final int FERMENTATION_DURATION_COMPOST = 250;
    private static final int FERMENTATION_DURATION_MULCH = 250;

    private static final int FERMENTED_CYCLE_FERTILIZER = 56;
    private static final int FERMENTED_CYCLE_COMPOST = 48;
    private static final int FERMENTED_CYCLE_MULCH = 48;

    private static final int FERMENTED_SAPLING = 250;
    private static final int FERMENTED_CACTI = 50;
    private static final int FERMENTED_WHEAT = 50;
    private static final int FERMENTED_CANE = 50;
    private static final int FERMENTED_MUSHROOM = 50;

    private static final int SQUEEZED_LIQUID_SEED = 10;
    private static final int SQUEEZED_LIQUID_APPLE = 200;
    private static final int SQUEEZED_MULCH_APPLE = 20;

    private static final Map<String, GameModeConfig> CONFIGS = new HashMap<>();

    private final String identifier;
    private final Map<String, Boolean> booleanSettings = new HashMap<>();
    private final Map<String, Integer> integerSettings = new HashMap<>();
    private final Map<String, Float> floatSettings = new HashMap<>();

    /**
     * Registers the configuration file for every game mode.
     *
     * Call this during Forestry's mod construction, before Forge loads
     * configuration files.
     */
    public static void registerConfigs() {
        for (String identifier : GAME_MODES) {
            if (CONFIGS.containsKey(identifier)) {
                continue;
            }

            GameModeConfig config = new GameModeConfig();
            CONFIGS.put(identifier, config);

            ModLoadingContext.get().registerConfig(
                    ModConfig.Type.COMMON,
                    config.spec,
                    "gamemodes/" + identifier + ".toml"
            );
        }
    }

    public GameMode(String identifier) {
        this.identifier = identifier;

        GameModeConfig config = CONFIGS.get(identifier);

        if (config == null) {
            throw new IllegalStateException(
                    "Game mode configuration has not been registered: " + identifier
            );
        }

        loadSettings(config);
    }

    private void loadSettings(GameModeConfig config) {
        floatSettings.put(
                "energy.demand.modifier",
                config.energyDemandModifier.get().floatValue()
        );

        booleanSettings.put(
                "energy.engine.clockwork",
                config.engineClockwork.get()
        );

        integerSettings.put(
                "farms.fertilizer.modifier",
                config.farmFertilizerModifier.get()
        );

        floatSettings.put(
                "fuel.ethanol.generator",
                config.ethanolGenerator.get().floatValue()
        );

        floatSettings.put(
                "fuel.ethanol.combustion",
                config.ethanolCombustion.get().floatValue()
        );

        floatSettings.put(
                "fuel.biomass.generator",
                config.biomassGenerator.get().floatValue()
        );

        floatSettings.put(
                "fuel.biomass.biogas",
                config.biomassBiogas.get().floatValue()
        );

        integerSettings.put("recipe.output.fertilizer.apatite",
                config.recipeFertilizerApatite.get());

        integerSettings.put("recipe.output.fertilizer.ash",
                config.recipeFertilizerAsh.get());

        integerSettings.put("recipe.output.compost.wheat",
                config.recipeCompostWheat.get());

        integerSettings.put("recipe.output.compost.ash",
                config.recipeCompostAsh.get());

        integerSettings.put("recipe.output.humus.fertilizer",
                config.recipeHumusFertilizer.get());

        integerSettings.put("recipe.output.humus.compost",
                config.recipeHumusCompost.get());

        integerSettings.put("recipe.output.bogearth.bucket",
                config.recipeBogEarthBucket.get());

        integerSettings.put("recipe.output.bogearth.can",
                config.recipeBogEarthCan.get());

        integerSettings.put("recipe.output.can",
                config.recipeCan.get());

        integerSettings.put("recipe.output.capsule",
                config.recipeCapsule.get());

        integerSettings.put("recipe.output.refractory",
                config.recipeRefractory.get());

        integerSettings.put("fermenter.cycles.fertilizer",
                config.fermenterCyclesFertilizer.get());

        integerSettings.put("fermenter.cycles.compost",
                config.fermenterCyclesCompost.get());

        integerSettings.put("fermenter.cycles.mulch",
                config.fermenterCyclesMulch.get());

        integerSettings.put("fermenter.value.fertilizer",
                config.fermenterValueFertilizer.get());

        integerSettings.put("fermenter.value.compost",
                config.fermenterValueCompost.get());

        integerSettings.put("fermenter.value.mulch",
                config.fermenterValueMulch.get());

        integerSettings.put("fermenter.yield.sapling",
                config.fermenterYieldSapling.get());

        integerSettings.put("fermenter.yield.cactus",
                config.fermenterYieldCactus.get());

        integerSettings.put("fermenter.yield.wheat",
                config.fermenterYieldWheat.get());

        integerSettings.put("fermenter.yield.cane",
                config.fermenterYieldCane.get());

        integerSettings.put("fermenter.yield.mushroom",
                config.fermenterYieldMushroom.get());

        integerSettings.put("squeezer.liquid.seed",
                config.squeezerLiquidSeed.get());

        integerSettings.put("squeezer.liquid.apple",
                config.squeezerLiquidApple.get());

        integerSettings.put("squeezer.mulch.apple",
                config.squeezerMulchApple.get());
    }

    @Override
    public int getIntegerSetting(String ident) {
        Integer value = integerSettings.get(ident);

        if (value != null) {
            return value;
        }

        Log.warning("No such setting: " + ident);
        return -1;
    }

    @Override
    public float getFloatSetting(String ident) {
        Float value = floatSettings.get(ident);

        if (value != null) {
            return value;
        }

        Log.warning("No such setting: " + ident);
        return 1.0F;
    }

    @Override
    public boolean getBooleanSetting(String ident) {
        Boolean value = booleanSettings.get(ident);

        if (value != null) {
            return value;
        }

        Log.warning("No such setting: " + ident);
        return false;
    }

    @Override
    public String getIdentifier() {
        return identifier;
    }

    private static class GameModeConfig {

        private final ForgeConfigSpec spec;

        private final ForgeConfigSpec.DoubleValue energyDemandModifier;
        private final ForgeConfigSpec.BooleanValue engineClockwork;

        private final ForgeConfigSpec.IntValue farmFertilizerModifier;

        private final ForgeConfigSpec.DoubleValue ethanolGenerator;
        private final ForgeConfigSpec.DoubleValue ethanolCombustion;
        private final ForgeConfigSpec.DoubleValue biomassGenerator;
        private final ForgeConfigSpec.DoubleValue biomassBiogas;

        private final ForgeConfigSpec.IntValue recipeFertilizerApatite;
        private final ForgeConfigSpec.IntValue recipeFertilizerAsh;
        private final ForgeConfigSpec.IntValue recipeCompostWheat;
        private final ForgeConfigSpec.IntValue recipeCompostAsh;
        private final ForgeConfigSpec.IntValue recipeHumusFertilizer;
        private final ForgeConfigSpec.IntValue recipeHumusCompost;
        private final ForgeConfigSpec.IntValue recipeBogEarthBucket;
        private final ForgeConfigSpec.IntValue recipeBogEarthCan;
        private final ForgeConfigSpec.IntValue recipeCan;
        private final ForgeConfigSpec.IntValue recipeCapsule;
        private final ForgeConfigSpec.IntValue recipeRefractory;

        private final ForgeConfigSpec.IntValue fermenterCyclesFertilizer;
        private final ForgeConfigSpec.IntValue fermenterCyclesCompost;
        private final ForgeConfigSpec.IntValue fermenterCyclesMulch;

        private final ForgeConfigSpec.IntValue fermenterValueFertilizer;
        private final ForgeConfigSpec.IntValue fermenterValueCompost;
        private final ForgeConfigSpec.IntValue fermenterValueMulch;

        private final ForgeConfigSpec.IntValue fermenterYieldSapling;
        private final ForgeConfigSpec.IntValue fermenterYieldCactus;
        private final ForgeConfigSpec.IntValue fermenterYieldWheat;
        private final ForgeConfigSpec.IntValue fermenterYieldCane;
        private final ForgeConfigSpec.IntValue fermenterYieldMushroom;

        private final ForgeConfigSpec.IntValue squeezerLiquidSeed;
        private final ForgeConfigSpec.IntValue squeezerLiquidApple;
        private final ForgeConfigSpec.IntValue squeezerMulchApple;

        private GameModeConfig() {
            ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

            builder.push("gamemode");

            builder.push("energy");
            energyDemandModifier = builder.defineInRange(
                    "demand.modifier", ENERGY_DEMAND_MODIFIER, 0.0D, 10.0D);
            engineClockwork = builder.define("engine.clockwork", true);
            builder.pop();

            builder.push("farms");
            farmFertilizerModifier = builder.defineInRange(
                    "fertilizer.modifier", FARM_FERTILIZER_MODIFIER, 0, 2000);
            builder.pop();

            builder.push("fuel.ethanol");
            ethanolGenerator = builder.defineInRange(
                    "generator", FUEL_MODIFIER, 0.0D, 10.0D);
            ethanolCombustion = builder.defineInRange(
                    "combustion", FUEL_MODIFIER, 0.0D, 10.0D);
            builder.pop();

            builder.push("fuel.biomass");
            biomassGenerator = builder.defineInRange(
                    "generator", FUEL_MODIFIER, 0.0D, 10.0D);
            biomassBiogas = builder.defineInRange(
                    "biogas", FUEL_MODIFIER, 0.0D, 10.0D);
            builder.pop();

            builder.push("recipe.output.fertilizer");
            recipeFertilizerApatite = defineInt(builder, "apatite", RECIPE_FERTILIZER_OUTPUT_APATITE);
            recipeFertilizerAsh = defineInt(builder, "ash", RECIPE_FERTILIZER_OUTPUT_ASH);
            builder.pop();

            builder.push("recipe.output.compost");
            recipeCompostWheat = defineInt(builder, "wheat", RECIPE_COMPOST_OUTPUT_WHEAT);
            recipeCompostAsh = defineInt(builder, "ash", RECIPE_COMPOST_OUTPUT_ASH);
            builder.pop();

            builder.push("recipe.output.humus");
            recipeHumusFertilizer = defineInt(builder, "fertilizer", RECIPE_HUMUS_OUTPUT_FERTILIZER);
            recipeHumusCompost = defineInt(builder, "compost", RECIPE_HUMUS_OUTPUT_COMPOST);
            builder.pop();

            builder.push("recipe.output.bogearth");
            recipeBogEarthBucket = defineInt(builder, "bucket", RECIPE_BOG_EARTH_OUTPUT_BUCKET);
            recipeBogEarthCan = defineInt(builder, "can", RECIPE_BOG_EARTH_OUTPUT_CANS);
            builder.pop();

            builder.push("recipe.output");
            recipeCan = defineInt(builder, "can", RECIPE_CAN_OUTPUT);
            recipeCapsule = defineInt(builder, "capsule", RECIPE_CAPSULE_OUTPUT);
            recipeRefractory = defineInt(builder, "refractory", RECIPE_REFRACTORY_OUTPUT);
            builder.pop();

            builder.push("fermenter.cycles");
            fermenterCyclesFertilizer = defineInt(builder, "fertilizer", FERMENTATION_DURATION_FERTILIZER);
            fermenterCyclesCompost = defineInt(builder, "compost", FERMENTATION_DURATION_COMPOST);
            fermenterCyclesMulch = defineInt(builder, "mulch", FERMENTATION_DURATION_MULCH);
            builder.pop();

            builder.push("fermenter.value");
            fermenterValueFertilizer = defineInt(builder, "fertilizer", FERMENTED_CYCLE_FERTILIZER);
            fermenterValueCompost = defineInt(builder, "compost", FERMENTED_CYCLE_COMPOST);
            fermenterValueMulch = defineInt(builder, "mulch", FERMENTED_CYCLE_MULCH);
            builder.pop();

            builder.push("fermenter.yield");
            fermenterYieldSapling = defineInt(builder, "sapling", FERMENTED_SAPLING);
            fermenterYieldCactus = defineInt(builder, "cactus", FERMENTED_CACTI);
            fermenterYieldWheat = defineInt(builder, "wheat", FERMENTED_WHEAT);
            fermenterYieldCane = defineInt(builder, "cane", FERMENTED_CANE);
            fermenterYieldMushroom = defineInt(builder, "mushroom", FERMENTED_MUSHROOM);
            builder.pop();

            builder.push("squeezer.liquid");
            squeezerLiquidSeed = defineInt(builder, "seed", SQUEEZED_LIQUID_SEED);
            squeezerLiquidApple = defineInt(builder, "apple", SQUEEZED_LIQUID_APPLE);
            builder.pop();

            builder.push("squeezer.mulch");
            squeezerMulchApple = defineInt(builder, "apple", SQUEEZED_MULCH_APPLE);
            builder.pop();

            builder.pop();

            spec = builder.build();
        }

        private static ForgeConfigSpec.IntValue defineInt(
                ForgeConfigSpec.Builder builder,
                String name,
                int defaultValue) {
            return builder.defineInRange(name, defaultValue, 0, 2000);
        }
    }
}
