
package dragonshoard.arboretum.lepidopterology;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.AlleleSpeciesRegisterEvent;
import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.api.lepidopterology.IAlleleButterflySpecies;
import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.api.recipes.RecipeManagers;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.recipes.RecipeUtil;
import dragonshoard.arboretum.genetics.Genetics;
import dragonshoard.arboretum.lepidopterology.entities.EntityButterfly;
import dragonshoard.arboretum.lepidopterology.genetics.ButterflyBranchDefinition;
import dragonshoard.arboretum.lepidopterology.genetics.ButterflyDefinition;
import dragonshoard.arboretum.lepidopterology.genetics.ButterflyFactory;
import dragonshoard.arboretum.lepidopterology.genetics.ButterflyMutationFactory;
import dragonshoard.arboretum.lepidopterology.genetics.ButterflyRoot;
import dragonshoard.arboretum.lepidopterology.genetics.MothDefinition;
import dragonshoard.arboretum.lepidopterology.genetics.alleles.ButterflyAlleles;
import dragonshoard.arboretum.lepidopterology.items.ItemMothDatabase;
import dragonshoard.arboretum.modules.BlankForestryModule;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.modules.ModuleHelper;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fluids.FluidStack;

@ForestryModule(
        containerID = Constants.ASSETS,
        moduleID = ForestryModuleUids.LEPIDOPTEROLOGY,
        name = "Lepidopterology",
        url = Constants.URL,
        unlocalizedDescription = "for.module.lepidopterology.description"
)
public class ModuleLepidopterology extends BlankForestryModule {

    private static final String CONFIG_FILE =
            "forestry/lepidopterology.toml";


    public static int spawnConstraint = 100;
    public static int entityConstraint = 1000;
    public static int maxDistance = 64;
    public static int maxLifespan = 24000 * 7;

    private static boolean allowPollination = true;
    public static final Map<String, Float> spawnRaritys = new HashMap<>();

    private static boolean spawnButterflysFromLeaves = true;
    private static boolean generateCocoons = false;
    private static float generateCocoonsAmount = 1.0F;

    private static float serumChance = 0.55F;
    private static float secondSerumChance = 0.0F;
    
    public static ItemMothDatabase lepidopteristDatabase;

    private static final LepidopterologyConfig CONFIG =
            new LepidopterologyConfig();

    /**
     * Registers the butterfly configuration once during Forestry startup.
     * Module discovery constructs temporary module instances, so this must
     * not run from the module constructor.
     */
    public static void registerConfig() {
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                CONFIG.spec,
                CONFIG_FILE
        );
    }

    /*
     * API setup
     */

    @Override
    public void setupAPI() {
        ButterflyManager.butterflyRoot = new ButterflyRoot();

        AlleleManager.alleleRegistry.registerSpeciesRoot(
                ButterflyManager.butterflyRoot
        );

        ButterflyManager.butterflyFactory = new ButterflyFactory();
        ButterflyManager.butterflyMutationFactory =
                new ButterflyMutationFactory();
    }

    /*
     * Items and blocks
     *
     * These are registered by ItemRegistration and BlockRegistration.
     */

    @Override
    public void registerItemsAndBlocks() {
        // Registration is handled by the central deferred registers.
    }

    /*
     * Pre-initialization
     */

    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(this);

        ButterflyBranchDefinition.createAlleles();
        ButterflyAlleles.registerCocoonAlleles();
        ButterflyAlleles.registerEffectAlleles();

        ButterflyDefinition.preInit();
        MothDefinition.preInit();

        MinecraftForge.EVENT_BUS.post(
                new AlleleSpeciesRegisterEvent<>(
                        ButterflyManager.butterflyRoot,
                        IAlleleButterflySpecies.class
                )
        );


        if (ModuleHelper.isEnabled(ForestryModuleUids.SORTING)) {
            LepidopterologyFilterRule.init();
            LepidopterologyFilterRuleType.init();
        }
    }

    /*
     * Module dependencies
     */

    @Override
    public Set<ResourceLocation> getDependencyUids() {
        Set<ResourceLocation> dependencies = new HashSet<>();

        dependencies.add(
                new ResourceLocation(
                        Constants.ASSETS,
                        ForestryModuleUids.CORE
                )
        );

        dependencies.add(
                new ResourceLocation(
                        Constants.ASSETS,
                        ForestryModuleUids.ARBORICULTURE
                )
        );

        return dependencies;
    }

    /*
     * Initialization
     */

    @Override
    public void doInit() {
        MothDefinition.initMoths();
        ButterflyDefinition.initButterflies();

        ButterflyAlleles.createLoot();

        MinecraftForge.EVENT_BUS.post(
                new AlleleSpeciesRegisterEvent<>(
                        ButterflyManager.butterflyRoot,
                        IAlleleButterflySpecies.class
                )
        );
        
        lepidopteristDatabase =
                ItemRegistration.LEPIDOPTERIST_DATABASE.get();

        Genetics.proxy.registerItem(lepidopteristDatabase);

        BlockRegistration.BUTTERFLY_CHEST.get().init();

        if (spawnButterflysFromLeaves) {
            TreeManager.treeRoot.registerLeafTickHandler(
                    new ButterflySpawner()
            );
        }
    }

    /*
     * Recipes
     */

    @Override
    public void registerRecipes() {
        RecipeUtil.addRecipe(
                "butterfly_chest",
                new ItemStack(BlockRegistration.BUTTERFLY_CHEST.get()),
                " # ",
                "XYX",
                "XXX",
                '#', "blockGlass",
                'X', ItemRegistration.BUTTERFLY_GE.get(),
                'Y', "chestWood"
        );
        
        RecipeManagers.carpenterManager.addRecipe(
                100,
                new FluidStack(Fluids.WATER, 2000),
                ItemStack.EMPTY,
                new ItemStack(lepidopteristDatabase),
                "X#X",
                "YEY",
                "RDR",
                '#', Blocks.GLASS_PANE,
                'X', Items.GOLD_INGOT,
                'Y', "ingotBronze",
                'R', Items.REDSTONE,
                'D', Items.DIAMOND,
                'E', Items.EMERALD
        );
    }

    /*
     * Configuration
     */

    private static void applyConfig() {
        spawnConstraint = CONFIG.spawnConstraint.get();
        entityConstraint = CONFIG.entityConstraint.get();
        maxDistance = CONFIG.maxDistance.get();
        maxLifespan = CONFIG.maxLifespan.get();

        allowPollination = CONFIG.allowPollination.get();
        spawnButterflysFromLeaves =
                CONFIG.spawnButterflysFromLeaves.get();

        generateCocoons = CONFIG.generateCocoons.get();
        generateCocoonsAmount =
                CONFIG.generateCocoonsAmount.get().floatValue();

        serumChance = CONFIG.serumChance.get().floatValue();
        secondSerumChance =
                CONFIG.secondSerumChance.get().floatValue();

        spawnRaritys.clear();

        for (String entry : CONFIG.spawnRarity.get()) {
            String[] parts = entry.split(":", 2);

            if (parts.length != 2) {
                continue;
            }

            try {
                spawnRaritys.put(
                        parts[0],
                        Float.parseFloat(parts[1])
                );
            } catch (NumberFormatException exception) {
                // Ignore malformed rarity entries.
            }
        }
    }

    @Mod.EventBusSubscriber(
            modid = Constants.MOD_ID,
            bus = Mod.EventBusSubscriber.Bus.MOD
    )
    public static final class ConfigEvents {

        private ConfigEvents() {
        }

        @SubscribeEvent
        public static void onConfigLoading(
                net.minecraftforge.fml.event.config.ModConfigEvent.Loading event
        ) {
            if (event.getConfig().getSpec() == CONFIG.spec) {
                applyConfig();
            }
        }

        @SubscribeEvent
        public static void onConfigReloading(
                net.minecraftforge.fml.event.config.ModConfigEvent.Reloading event
        ) {
            if (event.getConfig().getSpec() == CONFIG.spec) {
                applyConfig();
            }
        }
    }

    private static final class LepidopterologyConfig {

        private final ForgeConfigSpec spec;

        private final ForgeConfigSpec.IntValue spawnConstraint;
        private final ForgeConfigSpec.IntValue entityConstraint;
        private final ForgeConfigSpec.IntValue maxDistance;
        private final ForgeConfigSpec.IntValue maxLifespan;

        private final ForgeConfigSpec.BooleanValue allowPollination;
        private final ForgeConfigSpec.BooleanValue spawnButterflysFromLeaves;

        private final ForgeConfigSpec.BooleanValue generateCocoons;
        private final ForgeConfigSpec.DoubleValue generateCocoonsAmount;

        private final ForgeConfigSpec.DoubleValue serumChance;
        private final ForgeConfigSpec.DoubleValue secondSerumChance;

        private final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>>
                spawnRarity;

        private LepidopterologyConfig() {
            ForgeConfigSpec.Builder builder =
                    new ForgeConfigSpec.Builder();

            builder.push("butterfly");

            builder.push("entities");

            spawnConstraint = builder.defineInRange(
                    "spawn.limit", 100, 0, 500
            );

            entityConstraint = builder.defineInRange(
                    "maximum", 1000, 0, 5000
            );

            maxDistance = builder.defineInRange(
                    "maxDistance", 64, 0, 256
            );

            maxLifespan = builder.defineInRange(
                    "maxLifespan", 24000 * 7, 0, Integer.MAX_VALUE
            );

            allowPollination = builder.define(
                    "pollination", true
            );

            spawnButterflysFromLeaves = builder.define(
                    "spawn.leaves", true
            );

            builder.pop();

            builder.push("cocoons");

            generateCocoons = builder.define(
                    "generate", false
            );

            generateCocoonsAmount = builder.defineInRange(
                    "amount", 1.0D, 0.0D, 10.0D
            );

            serumChance = builder.defineInRange(
                    "serum", 0.55D, 0.0D, 100.0D
            );

            secondSerumChance = builder.defineInRange(
                    "second.serum", 0.0D, 0.0D, 100.0D
            );

            builder.pop();

            builder.push("alleles");

            spawnRarity = builder.defineList(
                    "rarity",
                    java.util.List.of(),
                    value -> value instanceof String
            );

            builder.pop();
            builder.pop();

            spec = builder.build();
        }
    }

    /*
     * Public configuration accessors
     */

    public static boolean isPollinationAllowed() {
        return allowPollination;
    }

    public static boolean isSpawnButterflysFromLeaves() {
        return spawnButterflysFromLeaves;
    }

    public static boolean isGenerateCocoons() {
        return generateCocoons;
    }

    public static float getGenerateCocoonsAmount() {
        return generateCocoonsAmount;
    }

    public static float getSerumChance() {
        return serumChance;
    }

    public static float getSecondSerumChance() {
        return secondSerumChance;
    }

    /*
     * Entity events
     */

    @SubscribeEvent
    public void onEntityTravelToDimension(
            EntityTravelToDimensionEvent event
    ) {
        if (event.getEntity() instanceof EntityButterfly) {
            event.setCanceled(true);
        }
    }
}
