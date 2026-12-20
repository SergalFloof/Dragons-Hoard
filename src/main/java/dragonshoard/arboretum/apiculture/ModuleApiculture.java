package dragonshoard.arboretum.apiculture;

import com.google.common.base.Preconditions;
import com.mojang.brigadier.CommandDispatcher;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.fluids.FluidStack;
import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.FlowerManager;
import dragonshoard.arboretum.api.apiculture.IArmorApiarist;
import dragonshoard.arboretum.api.apiculture.hives.HiveManager;
import dragonshoard.arboretum.api.apiculture.hives.IHiveRegistry.HiveType;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IClassification;
import dragonshoard.arboretum.api.genetics.IFlowerAcceptableRule;
import dragonshoard.arboretum.api.genetics.IClassification.EnumClassLevel;
import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.api.recipes.RecipeManagers;
import dragonshoard.arboretum.apiculture.commands.CommandBee;
import dragonshoard.arboretum.apiculture.flowers.FlowerRegistry;
import dragonshoard.arboretum.apiculture.genetics.BeeBranchDefinition;
import dragonshoard.arboretum.apiculture.genetics.BeeDefinition;
import dragonshoard.arboretum.apiculture.genetics.BeeEffect;
import dragonshoard.arboretum.apiculture.genetics.BeeFactory;
import dragonshoard.arboretum.apiculture.genetics.BeeFlowerProvider;
import dragonshoard.arboretum.apiculture.genetics.BeeMutationFactory;
import dragonshoard.arboretum.apiculture.genetics.BeeRoot;
import dragonshoard.arboretum.apiculture.genetics.BeekeepingMode;
import dragonshoard.arboretum.apiculture.genetics.HiveDrop;
import dragonshoard.arboretum.apiculture.genetics.JubilanceFactory;
import dragonshoard.arboretum.apiculture.genetics.alleles.AlleleEffects;
import dragonshoard.arboretum.apiculture.items.BeeMiscItems;
import dragonshoard.arboretum.apiculture.items.EnumHoneyComb;
import dragonshoard.arboretum.apiculture.items.EnumHoneyDrop;
import dragonshoard.arboretum.apiculture.items.EnumPollenCluster;
import dragonshoard.arboretum.apiculture.items.EnumPropolis;
import dragonshoard.arboretum.apiculture.items.ItemHoneyComb;
import dragonshoard.arboretum.apiculture.network.PacketRegistryApiculture;
import dragonshoard.arboretum.apiculture.trigger.ApicultureTriggers;
import dragonshoard.arboretum.apiculture.worldgen.HiveDescription;
import dragonshoard.arboretum.apiculture.worldgen.HiveGenHelper;
import dragonshoard.arboretum.apiculture.worldgen.HiveRegistry;
import dragonshoard.arboretum.core.ISaveEventHandler;
import dragonshoard.arboretum.core.circuits.AlvearyCircuitRegistration;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.fluids.Fluids;
import dragonshoard.arboretum.core.items.ItemCraftingMaterial;
import dragonshoard.arboretum.core.items.ItemFruit;
import dragonshoard.arboretum.core.network.IPacketRegistry;
import dragonshoard.arboretum.core.proxy.Proxies;
import dragonshoard.arboretum.core.utils.OreDictUtil;
import dragonshoard.arboretum.food.items.ItemRegistryFood;
import dragonshoard.arboretum.modules.BlankForestryModule;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.modules.ModuleHelper;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.arboretum.registration.ItemRegistration;
import dragonshoard.arboretum.registration.LegacyRecipeRegistry;
import dragonshoard.core.util.Log;

@ForestryModule(
        containerID = Constants.ASSETS,
        moduleID = ForestryModuleUids.APICULTURE,
        name = "Apiculture",
        url = Constants.URL,
        unlocalizedDescription = "for.module.apiculture.description",
        lootTable = "apiculture"
)
public class ModuleApiculture extends BlankForestryModule {

    private static float secondPrincessChance = 0.0F;

    private static ItemRegistration items;
    private static BlockRegistration  blocks;
    private static HiveRegistry hiveRegistry;

    public static String beekeepingMode = "NORMAL";

    public static int ticksPerBeeWorkCycle = 550;

    public static boolean hivesDamageOnPeaceful = false;
    public static boolean hivesDamageUnderwater = true;
    public static boolean hivesDamageOnlyPlayers = false;
    public static boolean hiveDamageOnAttack = true;
    public static boolean hiveDamagePierceArmor = true;
    public static boolean doSelfPollination = true;

    public static int maxFlowersSpawnedPerHive = 20;

    public static ItemRegistration getItems() {
        return Preconditions.checkNotNull(items);
    }

    public static BlockRegistration getBlocks() {
        return Preconditions.checkNotNull(blocks);
    }

    public static HiveRegistry getHiveRegistry() {
        return Preconditions.checkNotNull(hiveRegistry);
    }

    /*
     * API setup
     */

    @Override
    public void setupAPI() {
        hiveRegistry = new HiveRegistry();

        HiveManager.hiveRegistry = hiveRegistry;
        HiveManager.genHelper = new HiveGenHelper();

        FlowerManager.flowerRegistry = new FlowerRegistry();

        BeeManager.commonVillageBees = new ArrayList<>();
        BeeManager.uncommonVillageBees = new ArrayList<>();

        BeeManager.beeFactory = new BeeFactory();
        BeeManager.beeMutationFactory = new BeeMutationFactory();
        BeeManager.jubilanceFactory = new JubilanceFactory();
        BeeManager.armorApiaristHelper = new ArmorApiaristHelper();

        BeeManager.beeRoot = new BeeRoot();

        AlleleManager.alleleRegistry.registerSpeciesRoot(
                BeeManager.beeRoot
        );

        BeeManager.beeRoot.registerBeekeepingMode(BeekeepingMode.easy);
        BeeManager.beeRoot.registerBeekeepingMode(BeekeepingMode.normal);
        BeeManager.beeRoot.registerBeekeepingMode(BeekeepingMode.hard);
        BeeManager.beeRoot.registerBeekeepingMode(BeekeepingMode.hardcore);
        BeeManager.beeRoot.registerBeekeepingMode(BeekeepingMode.insane);
    }

    /*
     * Capability registration
     */

    @Mod.EventBusSubscriber(
            modid = Constants.MOD_ID,
            bus = Mod.EventBusSubscriber.Bus.MOD
    )
    public static class CapabilityRegistration {

        @SubscribeEvent
        public static void registerCapabilities(
                RegisterCapabilitiesEvent event
        ) {
            event.register(IArmorApiarist.class);
        }
    }

    /*
     * Items and blocks
     */

    @Override
    public void registerItemsAndBlocks() {
       
    }

    /*
     * Pre-initialization
     */

    @Override
    public void preInit() {
        BeeDefinition.preInit();

        MinecraftForge.EVENT_BUS.register(this);

        

        if (ModuleHelper.isEnabled(ForestryModuleUids.SORTING)) {
            ApicultureFilterRuleType.init();
            ApicultureFilterRule.init();
        }
    }

    @Override
    public void registerTriggers() {
        ApicultureTriggers.initialize();
    }

    /*
     * Initialization
     */

    @Override
    public void doInit() {
    	AlvearyCircuitRegistration.register();
    	
        initFlowerRegistry();
        BeeFlowerProvider.registerAll();

        /*
         * Bee genetics
         */
        createAlleles();
        BeeEffect.doInit();
        BeeDefinition.initBees();
        
        // Register the Bee Dictionary with Forestry's model system.
        Proxies.common.registerItem(
                ItemRegistration.BEE_DICTIONARY.get()
        );

        /*
         * Hive definitions and drops
         */
        createHives();
        registerBeehiveDrops();

        /*
         * Bee-related registrations
         */
        BeeManager.inducers.put(
                new ItemStack(ItemRegistration.ROYAL_JELLY.get()),
                10
        );

        BeeManager.commonVillageBees.add(
                BeeDefinition.FOREST.getGenome()
        );
        BeeManager.commonVillageBees.add(
                BeeDefinition.MEADOWS.getGenome()
        );
        BeeManager.commonVillageBees.add(
                BeeDefinition.MODEST.getGenome()
        );
        BeeManager.commonVillageBees.add(
                BeeDefinition.MARSHY.getGenome()
        );
        BeeManager.commonVillageBees.add(
                BeeDefinition.WINTRY.getGenome()
        );
        BeeManager.commonVillageBees.add(
                BeeDefinition.TROPICAL.getGenome()
        );

        BeeManager.uncommonVillageBees.add(
                BeeDefinition.FOREST.getRainResist().getGenome()
        );
        BeeManager.uncommonVillageBees.add(
                BeeDefinition.COMMON.getGenome()
        );
        BeeManager.uncommonVillageBees.add(
                BeeDefinition.VALIANT.getGenome()
        );

        BlockRegistration.APIARY.get().init();
        BlockRegistration.BEE_HOUSE.get().init();
        BlockRegistration.BEE_CHEST.get().init();
    }

    @Override
    public void postInit() {
        // Loot tables are now supplied through datapack JSON.
    }

    /*
     * Flower registry
     */

    private void initFlowerRegistry() {
        FlowerRegistry flowerRegistry =
                (FlowerRegistry) FlowerManager.flowerRegistry;

        flowerRegistry.registerAcceptableFlowerRule(
                new EndFlowerAcceptableRule(),
                FlowerManager.FlowerTypeEnd
        );

        // End flowers
        flowerRegistry.registerAcceptableFlower(
                Blocks.DRAGON_EGG,
                FlowerManager.FlowerTypeEnd
        );
        flowerRegistry.registerAcceptableFlower(
                Blocks.CHORUS_PLANT,
                FlowerManager.FlowerTypeEnd
        );
        flowerRegistry.registerAcceptableFlower(
                Blocks.CHORUS_FLOWER,
                FlowerManager.FlowerTypeEnd
        );

        // Jungle flowers
        flowerRegistry.registerAcceptableFlower(
                Blocks.VINE,
                FlowerManager.FlowerTypeJungle
        );
        flowerRegistry.registerAcceptableFlower(
                Blocks.TALL_GRASS,
                FlowerManager.FlowerTypeJungle
        );

        // Other acceptable plants
        flowerRegistry.registerAcceptableFlower(
                Blocks.WHEAT,
                FlowerManager.FlowerTypeWheat
        );
        flowerRegistry.registerAcceptableFlower(
                Blocks.PUMPKIN_STEM,
                FlowerManager.FlowerTypeGourd
        );
        flowerRegistry.registerAcceptableFlower(
                Blocks.MELON_STEM,
                FlowerManager.FlowerTypeGourd
        );
        flowerRegistry.registerAcceptableFlower(
                Blocks.NETHER_WART,
                FlowerManager.FlowerTypeNether
        );
        flowerRegistry.registerAcceptableFlower(
                Blocks.CACTUS,
                FlowerManager.FlowerTypeCacti
        );

        // Plantable flowers
        registerPlantableFlower(
                Blocks.DANDELION.defaultBlockState(),
                FlowerManager.FlowerTypeVanilla,
                FlowerManager.FlowerTypeSnow
        );

        registerPlantableFlower(
                Blocks.POPPY.defaultBlockState(),
                FlowerManager.FlowerTypeVanilla,
                FlowerManager.FlowerTypeSnow
        );

        registerPlantableFlower(
                Blocks.BLUE_ORCHID.defaultBlockState(),
                FlowerManager.FlowerTypeVanilla,
                FlowerManager.FlowerTypeSnow
        );

        registerPlantableFlower(
                Blocks.ALLIUM.defaultBlockState(),
                FlowerManager.FlowerTypeVanilla,
                FlowerManager.FlowerTypeSnow
        );

        registerPlantableFlower(
                Blocks.AZURE_BLUET.defaultBlockState(),
                FlowerManager.FlowerTypeVanilla,
                FlowerManager.FlowerTypeSnow
        );

        registerPlantableFlower(
                Blocks.RED_TULIP.defaultBlockState(),
                FlowerManager.FlowerTypeVanilla,
                FlowerManager.FlowerTypeSnow
        );

        registerPlantableFlower(
                Blocks.ORANGE_TULIP.defaultBlockState(),
                FlowerManager.FlowerTypeVanilla,
                FlowerManager.FlowerTypeSnow
        );

        registerPlantableFlower(
                Blocks.WHITE_TULIP.defaultBlockState(),
                FlowerManager.FlowerTypeVanilla,
                FlowerManager.FlowerTypeSnow
        );

        registerPlantableFlower(
                Blocks.PINK_TULIP.defaultBlockState(),
                FlowerManager.FlowerTypeVanilla,
                FlowerManager.FlowerTypeSnow
        );

        registerPlantableFlower(
                Blocks.OXEYE_DAISY.defaultBlockState(),
                FlowerManager.FlowerTypeVanilla,
                FlowerManager.FlowerTypeSnow
        );

        registerPlantableFlower(
                Blocks.CORNFLOWER.defaultBlockState(),
                FlowerManager.FlowerTypeVanilla,
                FlowerManager.FlowerTypeSnow
        );

        registerPlantableFlower(
                Blocks.LILY_OF_THE_VALLEY.defaultBlockState(),
                FlowerManager.FlowerTypeVanilla,
                FlowerManager.FlowerTypeSnow
        );

        registerPlantableFlower(
                Blocks.WITHER_ROSE.defaultBlockState(),
                FlowerManager.FlowerTypeVanilla,
                FlowerManager.FlowerTypeSnow
        );

        // Mushrooms
        flowerRegistry.registerPlantableFlower(
                Blocks.BROWN_MUSHROOM.defaultBlockState(),
                1.0D,
                FlowerManager.FlowerTypeMushrooms
        );

        flowerRegistry.registerPlantableFlower(
                Blocks.RED_MUSHROOM.defaultBlockState(),
                1.0D,
                FlowerManager.FlowerTypeMushrooms
        );

        // Cactus
        flowerRegistry.registerPlantableFlower(
                Blocks.CACTUS.defaultBlockState(),
                1.0D,
                FlowerManager.FlowerTypeCacti
        );

        // Flower pot contents are handled by their corresponding
        // potted block states in modern Minecraft.
        flowerRegistry.registerAcceptableFlower(
                Blocks.POTTED_POPPY,
                FlowerManager.FlowerTypeVanilla,
                FlowerManager.FlowerTypeSnow
        );

        flowerRegistry.registerAcceptableFlower(
                Blocks.POTTED_DANDELION,
                FlowerManager.FlowerTypeVanilla,
                FlowerManager.FlowerTypeSnow
        );

        flowerRegistry.registerAcceptableFlower(
                Blocks.POTTED_RED_MUSHROOM,
                FlowerManager.FlowerTypeMushrooms
        );

        flowerRegistry.registerAcceptableFlower(
                Blocks.POTTED_BROWN_MUSHROOM,
                FlowerManager.FlowerTypeMushrooms
        );

        flowerRegistry.registerAcceptableFlower(
                Blocks.POTTED_CACTUS,
                FlowerManager.FlowerTypeCacti
        );
    }

    private static void registerPlantableFlower(
            BlockState state,
            String... flowerTypes
    ) {
        FlowerManager.flowerRegistry.registerPlantableFlower(
                state,
                1.0D,
                flowerTypes
        );
    }

    /*
     * Hive drops
     */

    private static void registerBeehiveDrops() {
        HiveRegistry registry = getHiveRegistry();
        ItemHoneyComb honeyCombItem = ItemRegistration.BEE_COMBS.get();

        ItemStack honeyComb =
                honeyCombItem.get(EnumHoneyComb.HONEY, 1);

        registry.addDrops(
                HiveType.FOREST.getHiveUid(),
                new HiveDrop(0.80, BeeDefinition.FOREST, honeyComb)
                        .setIgnobleShare(0.7),
                new HiveDrop(
                        0.08,
                        BeeDefinition.FOREST.getRainResist(),
                        honeyComb
                ),
                new HiveDrop(0.03, BeeDefinition.VALIANT, honeyComb)
        );

        registry.addDrops(
                HiveType.MEADOWS.getHiveUid(),
                new HiveDrop(0.80, BeeDefinition.MEADOWS, honeyComb)
                        .setIgnobleShare(0.7),
                new HiveDrop(0.03, BeeDefinition.VALIANT, honeyComb)
        );

        ItemStack parchedComb =
                honeyCombItem.get(EnumHoneyComb.PARCHED, 1);

        registry.addDrops(
                HiveType.DESERT.getHiveUid(),
                new HiveDrop(0.80, BeeDefinition.MODEST, parchedComb)
                        .setIgnobleShare(0.7),
                new HiveDrop(0.03, BeeDefinition.VALIANT, parchedComb)
        );

        ItemStack silkyComb =
                honeyCombItem.get(EnumHoneyComb.SILKY, 1);

        registry.addDrops(
                HiveType.JUNGLE.getHiveUid(),
                new HiveDrop(0.80, BeeDefinition.TROPICAL, silkyComb)
                        .setIgnobleShare(0.7),
                new HiveDrop(0.03, BeeDefinition.VALIANT, silkyComb)
        );

        ItemStack mysteriousComb =
                honeyCombItem.get(EnumHoneyComb.MYSTERIOUS, 1);

        registry.addDrops(
                HiveType.END.getHiveUid(),
                new HiveDrop(0.90, BeeDefinition.ENDED, mysteriousComb)
        );

        ItemStack frozenComb =
                honeyCombItem.get(EnumHoneyComb.FROZEN, 1);

        registry.addDrops(
                HiveType.SNOW.getHiveUid(),
                new HiveDrop(0.80, BeeDefinition.WINTRY, frozenComb)
                        .setIgnobleShare(0.5),
                new HiveDrop(0.03, BeeDefinition.VALIANT, frozenComb)
        );

        ItemStack mossyComb =
                honeyCombItem.get(EnumHoneyComb.MOSSY, 1);

        registry.addDrops(
                HiveType.SWAMP.getHiveUid(),
                new HiveDrop(0.80, BeeDefinition.MARSHY, mossyComb)
                        .setIgnobleShare(0.4),
                new HiveDrop(0.03, BeeDefinition.VALIANT, mossyComb)
        );
        registry.addDrops(
                HiveType.WATER.getHiveUid(),
                new HiveDrop(0.80, BeeDefinition.WATER)
                        .setIgnobleShare(0.5),
                new HiveDrop(0.03, BeeDefinition.VALIANT)
                        .setIgnobleShare(0.5)
        );

        registry.addDrops(
                HiveType.ROCK.getHiveUid(),
                new HiveDrop(0.80, BeeDefinition.ROCK)
                        .setIgnobleShare(0.5),
                new HiveDrop(0.03, BeeDefinition.VALIANT)
                        .setIgnobleShare(0.5)
        );

        registry.addDrops(
                HiveType.NETHER.getHiveUid(),
                new HiveDrop(0.80, BeeDefinition.BASALT)
                        .setIgnobleShare(0.5),
                new HiveDrop(0.03, BeeDefinition.VALIANT)
                        .setIgnobleShare(0.5)
        );

        registry.addDrops(
                HiveType.MARBLE.getHiveUid(),
                new HiveDrop(0.80, BeeDefinition.MARBLE)
                        .setIgnobleShare(0.5),
                new HiveDrop(0.03, BeeDefinition.VALIANT)
                        .setIgnobleShare(0.5)
        );
    }

    /*
     * Hive definitions
     */

    private static void createHives() {
        HiveRegistry registry = getHiveRegistry();

        registry.registerHive(
                HiveType.FOREST.getHiveUid(),
                HiveDescription.FOREST
        );
        registry.registerHive(
                HiveType.MEADOWS.getHiveUid(),
                HiveDescription.MEADOWS
        );
        registry.registerHive(
                HiveType.DESERT.getHiveUid(),
                HiveDescription.DESERT
        );
        registry.registerHive(
                HiveType.JUNGLE.getHiveUid(),
                HiveDescription.JUNGLE
        );
        registry.registerHive(
                HiveType.END.getHiveUid(),
                HiveDescription.END
        );
        registry.registerHive(
                HiveType.SNOW.getHiveUid(),
                HiveDescription.SNOW
        );
        registry.registerHive(
                HiveType.SWAMP.getHiveUid(),
                HiveDescription.SWAMP
        );
        registry.registerHive(
                HiveType.WATER.getHiveUid(),
                HiveDescription.WATER
        );
        registry.registerHive(
                HiveType.ROCK.getHiveUid(),
                HiveDescription.ROCK
        );
        registry.registerHive(
                HiveType.NETHER.getHiveUid(),
                HiveDescription.NETHER
        );
        registry.registerHive(
                HiveType.MARBLE.getHiveUid(),
                HiveDescription.MARBLE
        );
    }

    /*
     * Bee classifications and alleles
     */

    private static void createAlleles() {
        IClassification hymnoptera =
                AlleleManager.alleleRegistry
                        .createAndRegisterClassification(
                                EnumClassLevel.ORDER,
                                "hymnoptera",
                                "Hymnoptera"
                        );

        AlleleManager.alleleRegistry
                .getClassification("class.insecta")
                .addMemberGroup(hymnoptera);

        IClassification apidae =
                AlleleManager.alleleRegistry
                        .createAndRegisterClassification(
                                EnumClassLevel.FAMILY,
                                "apidae",
                                "Apidae"
                        );

        hymnoptera.addMemberGroup(apidae);

        for (BeeBranchDefinition beeBranch
                : BeeBranchDefinition.values()) {
            apidae.addMemberGroup(beeBranch.getBranch());
        }

        AlleleEffects.registerAlleles();
    }

    public static double getSecondPrincessChance() {
        return secondPrincessChance;
    }

    private static void parseBeeBlacklist(String[] entries) {
        for (String entry : entries) {
            if (entry == null || entry.isBlank()) {
                continue;
            }

            Log.debug(
                    "Blacklisting bee species identified by " + entry
            );

            AlleleManager.alleleRegistry.blacklistAllele(entry);
        }
    }

    /*
     * Machine recipes
     */

    @Override
    public void registerRecipes() {
    	
        // ExtraBees custom hive frames

        ItemStack impregnatedFrame =
                new ItemStack(ItemRegistration.FRAME_IMPREGNATED.get());

        // Cocoa Frame
        LegacyRecipeRegistry.addShaped(
        		Constants.MOD_ID + ":cocoa_frame",
                new ItemStack(ItemRegistration.FRAME_COCOA.get()),
                " c ",
                "cFc",
                " c ",
                'F', impregnatedFrame,
                'c', Items.COCOA_BEANS
        );

        // Cage Frame
        LegacyRecipeRegistry.addShapeless(
        		Constants.MOD_ID + ":cage_frame",
                new ItemStack(ItemRegistration.FRAME_CAGE.get()),
                impregnatedFrame,
                Blocks.IRON_BARS
        );

        // Soul Frame
        LegacyRecipeRegistry.addShapeless(
        		Constants.MOD_ID + ":soul_frame",
                new ItemStack(ItemRegistration.FRAME_SOUL.get()),
                impregnatedFrame,
                Blocks.SOUL_SAND
        );

        // Clay Frame
        LegacyRecipeRegistry.addShaped(
        		Constants.MOD_ID + ":clay_frame",
                new ItemStack(ItemRegistration.FRAME_CLAY.get()),
                " c ",
                "cFc",
                " c ",
                'F', impregnatedFrame,
                'c', Items.CLAY_BALL
        );
        // Apiculture crafting recipes. These are added to the vanilla crafting
        // recipe manager so JEI can display them alongside datapack recipes.
        ItemStack wovenSilk =
                ItemCraftingMaterial.createStack("woven_silk", 1);
        ItemStack scentedPaneling =
                ItemCraftingMaterial.createStack("scented_paneling", 1);
        ItemStack alvearyPlain =
                new ItemStack(BlockRegistration.ALVEARY_PLAIN.get());

        // Pulsating mesh is crafted from five pulsating propolis.
        LegacyRecipeRegistry.addShaped(
                "pulsating_mesh",
                ItemCraftingMaterial.createStack("pulsating_mesh", 1),
                "# #", " # ", "# #",
                '#', createOverlayStack(
                        ItemRegistration.PROPOLIS.get(),
                        EnumPropolis.PULSATING.ordinal()
                )
        );

        // Food recipes are registered here in the original Forestry module.
        if (ModuleHelper.isEnabled(ForestryModuleUids.FOOD)) {
            ItemRegistryFood foodItems =
                    dragonshoard.arboretum.food.ModuleFood.getItems();
            ItemStack honeyDrop =
                    createOverlayStack(ItemRegistration.HONEY_DROP.get(), 0);
            ItemStack emptyWaxCapsule =
                    new ItemStack(ItemRegistration.CAPSULE.get());
            ItemStack honeydew =
                    new ItemStack(ItemRegistration.HONEYDEW.get());
            ItemStack royalJelly =
                    new ItemStack(ItemRegistration.ROYAL_JELLY.get());

            LegacyRecipeRegistry.addShaped(
                    "honeyed_slice",
                    new ItemStack(foodItems.honeyedSlice, 4),
                    "###", "#X#", "###",
                    '#', honeyDrop,
                    'X', Items.BREAD
            );

            LegacyRecipeRegistry.addShaped(
                    "honey_pot",
                    new ItemStack(foodItems.honeyPot),
                    "# #", " X ", "# #",
                    '#', honeyDrop,
                    'X', emptyWaxCapsule
            );

            LegacyRecipeRegistry.addShaped(
                    "ambrosia",
                    new ItemStack(foodItems.ambrosia),
                    "#Y#", "XXX", "###",
                    '#', honeydew,
                    'X', royalJelly,
                    'Y', emptyWaxCapsule
            );
        }

        // Apiarist's armor.
        LegacyRecipeRegistry.addShaped(
                "apiarist_hat",
                new ItemStack(ItemRegistration.APIARIST_HELMET.get()),
                "###", "# #",
                '#', wovenSilk
        );

        LegacyRecipeRegistry.addShaped(
                "apiarist_chest",
                new ItemStack(ItemRegistration.APIARIST_CHEST.get()),
                "# #", "###", "###",
                '#', wovenSilk
        );
        LegacyRecipeRegistry.addShaped(
                "apiarist_legs",
                new ItemStack(ItemRegistration.APIARIST_LEGS.get()),
                "###", "# #", "# #",
                '#', wovenSilk
        );
        LegacyRecipeRegistry.addShaped(
                "apiarist_boots",
                new ItemStack(ItemRegistration.APIARIST_BOOTS.get()),
                "# #", "# #",
                '#', wovenSilk
        );

        // Bee-handling tools and equipment.
        LegacyRecipeRegistry.addShaped(
                "habitat_locator",
                new ItemStack(ItemRegistration.HABITAT_LOCATOR.get()),
                " X ", "X#X", " X ",
                '#', OreDictUtil.DUST_REDSTONE,
                'X', OreDictUtil.INGOT_BRONZE
        );
        LegacyRecipeRegistry.addShaped(
                "scoop",
                new ItemStack(ItemRegistration.SCOOP.get()),
                "#X#", "###", " # ",
                '#', OreDictUtil.STICK_WOOD,
                'X', OreDictUtil.BLOCK_WOOL
        );
        LegacyRecipeRegistry.addShaped(
                "smoker",
                new ItemStack(ItemRegistration.SMOKER.get()),
                "LS#", "LF#", "###",
                '#', OreDictUtil.INGOT_TIN,
                'S', OreDictUtil.STICK_WOOD,
                'F', Items.FLINT_AND_STEEL,
                'L', Items.LEATHER
        );
        LegacyRecipeRegistry.addShaped(
                "frame_untreated",
                new ItemStack(ItemRegistration.FRAME_UNTREATED.get()),
                "###", "#S#", "###",
                '#', OreDictUtil.STICK_WOOD,
                'S', Items.STRING
        );
        LegacyRecipeRegistry.addShaped(
                "frame_impregnated",
                new ItemStack(ItemRegistration.FRAME_IMPREGNATED.get()),
                "###", "#S#", "###",
                '#', new ItemStack(ItemRegistration.IMPREGNATED_STICK.get()),
                'S', Items.STRING
        );

        

        // Alveary multiblock and its functional blocks.
        LegacyRecipeRegistry.addShaped(
                "alveary_plain",
                alvearyPlain,
                "###", "#X#", "###",
                'X', new ItemStack(ItemRegistration.IMPREGNATED_CASING.get()),
                '#', scentedPaneling
        );
        LegacyRecipeRegistry.addShaped(
                "alveary_swarmer",
                new ItemStack(BlockRegistration.ALVEARY_SWARMER.get()),
                "#G#", " X ", "#G#",
                '#', ((dragonshoard.arboretum.core.items.ItemElectronTube)
                        ItemRegistration.THERMIONIC_TUBES.get()).get(
                        dragonshoard.arboretum.core.items.EnumElectronTube.DIAMOND, 1),
                'X', alvearyPlain,
                'G', OreDictUtil.INGOT_GOLD
        );
        LegacyRecipeRegistry.addShaped(
                "alveary_fan",
                new ItemStack(BlockRegistration.ALVEARY_FAN.get()),
                "I I", " X ", "I#I",
                '#', ((dragonshoard.arboretum.core.items.ItemElectronTube)
                        ItemRegistration.THERMIONIC_TUBES.get()).get(
                        dragonshoard.arboretum.core.items.EnumElectronTube.GOLD, 1),
                'X', alvearyPlain,
                'I', OreDictUtil.INGOT_IRON
        );
        LegacyRecipeRegistry.addShaped(
                "alveary_heater",
                new ItemStack(BlockRegistration.ALVEARY_HEATER.get()),
                "#I#", " X ", "YYY",
                '#', ((dragonshoard.arboretum.core.items.ItemElectronTube)
                        ItemRegistration.THERMIONIC_TUBES.get()).get(
                        dragonshoard.arboretum.core.items.EnumElectronTube.GOLD, 1),
                'X', alvearyPlain,
                'I', OreDictUtil.INGOT_IRON,
                'Y', Items.STONE
        );
        LegacyRecipeRegistry.addShaped(
                "alveary_hygro",
                new ItemStack(BlockRegistration.ALVEARY_HYGRO.get()),
                "GIG", "GXG", "GIG",
                'X', alvearyPlain,
                'I', OreDictUtil.INGOT_IRON,
                'G', Blocks.GLASS
        );
        LegacyRecipeRegistry.addShaped(
                "alveary_stabiliser",
                new ItemStack(BlockRegistration.ALVEARY_STABILISER.get()),
                "G G", "GXG", "G G",
                'X', alvearyPlain,
                'G', OreDictUtil.GEM_QUARTZ
        );
        LegacyRecipeRegistry.addShaped(
                "alveary_sieve",
                new ItemStack(BlockRegistration.ALVEARY_SIEVE.get()),
                "III", " X ", "WWW",
                'X', alvearyPlain,
                'I', OreDictUtil.INGOT_IRON,
                'W', wovenSilk
        );

        // Apiary, bee house, and bee storage.
        LegacyRecipeRegistry.addShaped(
                "apiary",
                new ItemStack(BlockRegistration.APIARY.get()),
                "XXX", "#C#", "###",
                'X', OreDictUtil.SLAB_WOOD,
                '#', OreDictUtil.PLANK_WOOD,
                'C', new ItemStack(ItemRegistration.IMPREGNATED_CASING.get())
        );
        LegacyRecipeRegistry.addShaped(
                "bee_chest",
                new ItemStack(BlockRegistration.BEE_CHEST.get()),
                " # ", "XYX", "XXX",
                '#', Blocks.GLASS,
                'X', OreDictUtil.BEE_COMB,
                'Y', Blocks.CHEST
        );
        LegacyRecipeRegistry.addShaped(
                "bee_house",
                new ItemStack(BlockRegistration.BEE_HOUSE.get()),
                "XXX", "#C#", "###",
                'X', OreDictUtil.SLAB_WOOD,
                '#', OreDictUtil.PLANK_WOOD,
                'C', OreDictUtil.BEE_COMB
        );

        // Beeswax mould.
        LegacyRecipeRegistry.addShaped(
                "wax_cast",
                new ItemStack(ItemRegistration.WAX_CAST.get()),
                "###", "# #", "###",
                '#', new ItemStack(ItemRegistration.BEESWAX.get())
        );

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)) {
            ItemStack beeswax = new ItemStack(ItemRegistration.BEESWAX.get());

            RecipeManagers.carpenterManager.addRecipe(
                    50,
                    Fluids.FOR_HONEY.getFluid(500),
                    ItemStack.EMPTY,
                    ItemCraftingMaterial.createStack("scented_paneling", 1),
                    " J ",
                    "###",
                    "WPW",
                    '#', OreDictUtil.PLANK_WOOD,
                    'J', new ItemStack(ItemRegistration.ROYAL_JELLY.get()),
                    'W', beeswax,
                    'P', ItemRegistration.POLLEN.get().get(
                            EnumPollenCluster.NORMAL,
                            1
                    )
            );

            RecipeManagers.carpenterManager.addRecipe(
                    30,
                    new FluidStack(
                            net.minecraft.world.level.material.Fluids.WATER,
                            600
                    ),
                    ItemStack.EMPTY,
                    BlockRegistration.CANDLE.get().getUnlitCandle(24),
                    " X ",
                    "###",
                    "###",
                    '#', beeswax,
                    'X', Items.STRING
            );

            RecipeManagers.carpenterManager.addRecipe(
                    10,
                    new FluidStack(
                            net.minecraft.world.level.material.Fluids.WATER,
                            200
                    ),
                    ItemStack.EMPTY,
                    BlockRegistration.CANDLE.get().getUnlitCandle(6),
                    "#X#",
                    '#', beeswax,
                    'X', ItemCraftingMaterial.createStack("silk_wisp", 1)
            );

            // Honey drops and honeydew are squeezed into liquid honey.
            FluidStack liquidHoney =
                    Fluids.FOR_HONEY.getFluid(Constants.FLUID_PER_HONEY_DROP);
            if (liquidHoney != null) {
                ItemStack honeyDropForSqueezer =
                        createOverlayStack(ItemRegistration.HONEY_DROP.get(), 0);
                ItemStack honeydewForSqueezer =
                        new ItemStack(ItemRegistration.HONEYDEW.get());
                ItemStack propolisRemnant =
                        createOverlayStack(
                                ItemRegistration.PROPOLIS.get(),
                                EnumPropolis.NORMAL.ordinal()
                        );

                RecipeManagers.squeezerManager.addRecipe(
                        10,
                        honeyDropForSqueezer,
                        liquidHoney,
                        propolisRemnant,
                        5
                );
                RecipeManagers.squeezerManager.addRecipe(
                        10,
                        honeydewForSqueezer,
                        liquidHoney
                );
             // Colored honey drops return their dye remnant when squeezed.
                registerColoredHoneyDropSqueezerRecipe(EnumHoneyDrop.RED, liquidHoney);
                registerColoredHoneyDropSqueezerRecipe(EnumHoneyDrop.YELLOW, liquidHoney);
                registerColoredHoneyDropSqueezerRecipe(EnumHoneyDrop.BLUE, liquidHoney);
                registerColoredHoneyDropSqueezerRecipe(EnumHoneyDrop.GREEN, liquidHoney);
                registerColoredHoneyDropSqueezerRecipe(EnumHoneyDrop.BLACK, liquidHoney);
                registerColoredHoneyDropSqueezerRecipe(EnumHoneyDrop.WHITE, liquidHoney);
                registerColoredHoneyDropSqueezerRecipe(EnumHoneyDrop.BROWN, liquidHoney);
            }

            // Honeydew fermented with liquid honey produces short mead.
            FluidStack shortMead = Fluids.SHORT_MEAD.getFluid(1);
            FluidStack honey = Fluids.FOR_HONEY.getFluid(1);
            if (shortMead != null && honey != null) {
                RecipeManagers.fermenterManager.addRecipe(
                        new ItemStack(ItemRegistration.HONEYDEW.get()),
                        500,
                        1.0F,
                        shortMead,
                        honey
                );
            }
        }

        ItemHoneyComb combs = ItemRegistration.BEE_COMBS.get();
        ItemStack beeswax = new ItemStack(ItemRegistration.BEESWAX.get());
        ItemStack refractoryWax = new ItemStack(ItemRegistration.REFRACTORY_WAX.get());
        ItemStack honeyDrop = createOverlayStack(ItemRegistration.HONEY_DROP.get(), 0);
        ItemStack honeydew = new ItemStack(ItemRegistration.HONEYDEW.get());
        ItemStack propolis = createOverlayStack(ItemRegistration.PROPOLIS.get(), EnumPropolis.NORMAL.ordinal());
        ItemStack silkyPropolis = createOverlayStack(ItemRegistration.PROPOLIS.get(), EnumPropolis.SILKY.ordinal());
        ItemStack pulsatingPropolis = createOverlayStack(ItemRegistration.PROPOLIS.get(), EnumPropolis.PULSATING.ordinal());
        ItemStack crystallinePollen = createOverlayStack(ItemRegistration.POLLEN.get(), EnumPollenCluster.CRYSTALLINE.ordinal());
        ItemStack silkWisp = ItemCraftingMaterial.createStack("silk_wisp", 1);
        
     // ExtraBees colored honey-drop remnants.
        EnumHoneyDrop.RED.setRemnant(BeeMiscItems.RED_DYE.get(1));
        EnumHoneyDrop.YELLOW.setRemnant(BeeMiscItems.YELLOW_DYE.get(1));
        EnumHoneyDrop.BLUE.setRemnant(BeeMiscItems.BLUE_DYE.get(1));
        EnumHoneyDrop.GREEN.setRemnant(BeeMiscItems.GREEN_DYE.get(1));
        EnumHoneyDrop.BLACK.setRemnant(BeeMiscItems.BLACK_DYE.get(1));
        EnumHoneyDrop.WHITE.setRemnant(BeeMiscItems.WHITE_DYE.get(1));
        EnumHoneyDrop.BROWN.setRemnant(BeeMiscItems.BROWN_DYE.get(1));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.HONEY, 1),
                Map.of(beeswax, 1.0F, honeyDrop, 0.9F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.COCOA, 1),
                Map.of(beeswax, 1.0F, new ItemStack(Items.COCOA_BEANS), 0.5F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.SIMMERING, 1),
                Map.of(refractoryWax, 1.0F, new ItemStack(ItemRegistration.PHOSPHOR.get(), 2), 0.7F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.STRINGY, 1),
                Map.of(propolis, 1.0F, honeyDrop, 0.4F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.DRIPPING, 1),
                Map.of(honeydew, 1.0F, honeyDrop, 0.4F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.FROZEN, 1),
                Map.of(beeswax, 0.8F, honeyDrop, 0.7F,
                        new ItemStack(Items.SNOWBALL), 0.4F,
                        crystallinePollen, 0.2F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.SILKY, 1),
                Map.of(honeyDrop, 1.0F, silkyPropolis, 0.8F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.PARCHED, 1),
                Map.of(beeswax, 1.0F, honeyDrop, 0.9F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.MYSTERIOUS, 1),
                Map.of(pulsatingPropolis, 1.0F, honeyDrop, 0.4F));

        // Irradiated combs intentionally produce no items.
        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.IRRADIATED, 1),
                Map.of());

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.POWDERY, 1),
                Map.of(honeyDrop, 0.2F, beeswax, 0.2F,
                        new ItemStack(Items.GUNPOWDER), 0.9F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.WHEATEN, 1),
                Map.of(honeyDrop, 0.2F, beeswax, 0.2F,
                        new ItemStack(Items.WHEAT), 0.8F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.MOSSY, 1),
                Map.of(beeswax, 1.0F, honeyDrop, 0.9F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.MELLOW, 1),
                Map.of(honeydew, 0.6F, beeswax, 0.2F,
                        new ItemStack(Items.QUARTZ), 0.3F));

        // Additional comb variants introduced in this port.
        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.REDDENED, 1),
                Map.of(beeswax, 0.5F, honeyDrop, 0.5F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.DARKENED, 1),
                Map.of(beeswax, 0.5F, honeyDrop, 0.5F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.OMEGA, 1),
                Map.of(honeyDrop, 1.0F, silkWisp, 0.5F));

        RecipeManagers.centrifugeManager.addRecipe(5,
                silkyPropolis,
                Map.of(silkWisp, 0.6F, propolis, 0.1F));

        // ExtraBees comb recipes merged into Forestry.
        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.BARREN, 1),
                Map.of(beeswax, 1.0F, honeyDrop, 0.5F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.ROTTEN, 1),
                Map.of(beeswax, 0.2F, honeyDrop, 0.2F,
                        new ItemStack(Items.ROTTEN_FLESH), 0.8F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.BONE, 1),
                Map.of(beeswax, 0.2F, honeyDrop, 0.2F,
                        new ItemStack(Items.BONE_MEAL), 0.8F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.STONE, 1),
                Map.of(beeswax, 0.5F, honeyDrop, 0.25F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.COMPOST, 1),
                Map.of(honeyDrop, 0.25F,
                        new ItemStack(ItemRegistration.COMPOST.get()), 1.0F));

        Map<ItemStack, Float> sawdustProducts = new java.util.LinkedHashMap<>();
        sawdustProducts.put(honeyDrop, 0.25F);

        List<ItemStack> sawdustItems =
                OreDictUtil.getOres("forge:dusts/sawdust");

        if (sawdustItems.isEmpty()) {
            sawdustItems = OreDictUtil.getOres("sawdust");
        }

        if (!sawdustItems.isEmpty()) {
            EnumHoneyComb.SAWDUST.setActive(true);

            RecipeManagers.centrifugeManager.addRecipe(
                    20,
                    combs.get(EnumHoneyComb.SAWDUST, 1),
                    Map.of(
                            honeyDrop, 0.25F,
                            sawdustItems.get(0).copy(), 1.0F
                    )
            );
        } else {
            EnumHoneyComb.SAWDUST.setActive(false);
        }
        
        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.PULP, 1),
                Map.of(
                        new ItemStack(ItemRegistration.WOOD_PULP.get()), 1.0F
                ));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.MULCH, 1),
                Map.of(
                        new ItemStack(ItemRegistration.MULCH.get()), 1.0F
                ));
        
     // Certus comb requires an available Certus Quartz dust.
        List<ItemStack> certusDust =
                OreDictUtil.getOres("forge:dusts/certusQuartz");

        if (!certusDust.isEmpty()) {
            EnumHoneyComb.CERTUS.setActive(true);

            RecipeManagers.centrifugeManager.addRecipe(
                    20,
                    combs.get(EnumHoneyComb.CERTUS, 1),
                    Map.of(
                            honeyDrop, 0.25F,
                            new ItemStack(Items.QUARTZ), 0.25F,
                            certusDust.get(0).copy(), 0.20F
                    )
            );
        } else {
            EnumHoneyComb.CERTUS.setActive(false);
        }

        // Ender Pearl comb requires an available Ender Pearl dust.
        List<ItemStack> enderPearlDust =
                OreDictUtil.getOres("forge:dusts/enderPearl");

        if (!enderPearlDust.isEmpty()) {
            EnumHoneyComb.ENDERPEARL.setActive(true);

            RecipeManagers.centrifugeManager.addRecipe(
                    20,
                    combs.get(EnumHoneyComb.ENDERPEARL, 1),
                    Map.of(
                            honeyDrop, 0.25F,
                            enderPearlDust.get(0).copy(), 0.25F
                    )
            );
        } else {
            EnumHoneyComb.ENDERPEARL.setActive(false);
        }
        // ExtraBees honeycomb recipes.

        ItemStack milkDrop = createOverlayStack(
                ItemRegistration.HONEY_DROP.get(),
                EnumHoneyDrop.MILK.ordinal()
        );
        ItemStack appleDrop = createOverlayStack(
                ItemRegistration.HONEY_DROP.get(),
                EnumHoneyDrop.APPLE.ordinal()
        );
        ItemStack seedDrop = createOverlayStack(
                ItemRegistration.HONEY_DROP.get(),
                EnumHoneyDrop.SEED.ordinal()
        );
        ItemStack alcoholDrop = createOverlayStack(
                ItemRegistration.HONEY_DROP.get(),
                EnumHoneyDrop.ALCOHOL.ordinal()
        );
        ItemStack acidDrop = createOverlayStack(
                ItemRegistration.HONEY_DROP.get(),
                EnumHoneyDrop.ACID.ordinal()
        );
        ItemStack poisonDrop = createOverlayStack(
                ItemRegistration.HONEY_DROP.get(),
                EnumHoneyDrop.POISON.ordinal()
        );
        ItemStack iceDrop = createOverlayStack(
                ItemRegistration.HONEY_DROP.get(),
                EnumHoneyDrop.ICE.ordinal()
        );
        ItemStack waterPropolis = createOverlayStack(
                ItemRegistration.PROPOLIS.get(),
                EnumPropolis.WATER.ordinal()
        );
        ItemStack creosotePropolis = createOverlayStack(
                ItemRegistration.PROPOLIS.get(),
                EnumPropolis.CREOSOTE.ordinal()
        );

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.WATER, 1),
                Map.of(waterPropolis, 1.0F, honeyDrop, 0.9F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.MILK, 1),
                Map.of(milkDrop, 1.0F, honeyDrop, 0.9F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.FRUIT, 1),
                Map.of(appleDrop, 1.0F, honeyDrop, 0.9F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.SEED, 1),
                Map.of(seedDrop, 1.0F, honeyDrop, 0.9F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.ALCOHOL, 1),
                Map.of(alcoholDrop, 1.0F, honeyDrop, 0.9F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.REDSTONE, 1),
                Map.of(beeswax, 0.8F,
                        new ItemStack(Items.REDSTONE), 1.0F,
                        honeyDrop, 0.5F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.CLAY, 1),
                Map.of(beeswax, 0.25F,
                        honeyDrop, 0.8F,
                        new ItemStack(Items.CLAY_BALL), 0.8F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.OLD, 1),
                Map.of(beeswax, 1.0F, honeyDrop, 0.9F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.FUNGAL, 1),
                Map.of(beeswax, 0.9F,
                        new ItemStack(Blocks.BROWN_MUSHROOM_BLOCK), 1.0F,
                        new ItemStack(Blocks.RED_MUSHROOM_BLOCK), 0.75F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.CREOSOTE, 1),
                Map.of(creosotePropolis, 0.7F, honeyDrop, 0.5F));
        
        Item darkLatex =
                ForgeRegistries.ITEMS.getValue(
                        new ResourceLocation(
                                "changed", "dark_latex_goo"
                        )
                );

        Item whiteLatex =
                ForgeRegistries.ITEMS.getValue(
                        new ResourceLocation(
                                "changed", "white_latex_goo"
                        )
                );

        if (darkLatex != null && darkLatex != Items.AIR
                && whiteLatex != null && whiteLatex != Items.AIR) {
            EnumHoneyComb.LATEX.setActive(true);

            RecipeManagers.centrifugeManager.addRecipe(
                    20,
                    combs.get(EnumHoneyComb.LATEX, 1),
                    Map.of(
                            honeyDrop, 0.50F,
                            beeswax, 0.85F,
                            new ItemStack(darkLatex), 0.50F,
                            new ItemStack(whiteLatex), 0.50F
                    )
            );
        } else {
            EnumHoneyComb.LATEX.setActive(false);
        }
        
        EnumHoneyComb.COFFEE.setActive(true);

        RecipeManagers.centrifugeManager.addRecipe(
                20,
                combs.get(EnumHoneyComb.COFFEE, 1),
                Map.of(
                        beeswax, 0.90F,
                        honeyDrop, 0.75F,
                        ItemFruit.EnumFruit.COFFEE.getStack(), 0.75F
                )
        );
        
        EnumHoneyComb.CITRUS.setActive(true);

        RecipeManagers.centrifugeManager.addRecipe(
                20,
                combs.get(EnumHoneyComb.CITRUS, 1),
                Map.of(
                		ItemFruit.EnumFruit.ORANGE.getStack(), 1.00F,
                		ItemFruit.EnumFruit.LEMON.getStack(), 1.00F,
                		ItemFruit.EnumFruit.LIME.getStack(), 0.50F
                )
        );

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.ACIDIC, 1),
                Map.of(beeswax, 0.8F, acidDrop, 0.5F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.VENOMOUS, 1),
                Map.of(beeswax, 0.8F, poisonDrop, 0.8F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.SLIME, 1),
                Map.of(beeswax, 1.0F,
                        honeyDrop, 0.75F,
                        new ItemStack(Items.SLIME_BALL), 0.75F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.BLAZE, 1),
                Map.of(beeswax, 0.75F,
                        new ItemStack(Items.BLAZE_POWDER), 1.0F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.GLACIAL, 1),
                Map.of(iceDrop, 0.8F, honeyDrop, 0.75F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.GLOWSTONE, 1),
                Map.of(honeyDrop, 0.25F,
                        new ItemStack(Items.GLOWSTONE_DUST), 1.0F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.SHADOW, 1),
                Map.of(honeyDrop, 0.5F));
     // Metal combs.
        registerBeeMiscCombRecipe(EnumHoneyComb.COAL, BeeMiscItems.COAL_DUST,
                0.8F, 0.75F, combs, beeswax, honeyDrop);

        registerBeeMiscCombRecipe(EnumHoneyComb.IRON, BeeMiscItems.IRON_DUST,
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerBeeMiscCombRecipe(EnumHoneyComb.GOLD, BeeMiscItems.GOLD_DUST,
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerBeeMiscCombRecipe(EnumHoneyComb.COPPER, BeeMiscItems.COPPER_DUST,
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerBeeMiscCombRecipe(EnumHoneyComb.TIN, BeeMiscItems.TIN_DUST,
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerBeeMiscCombRecipe(EnumHoneyComb.SILVER, BeeMiscItems.SILVER_DUST,
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerBeeMiscCombRecipe(EnumHoneyComb.LEAD, BeeMiscItems.LEAD_DUST,
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerBeeMiscCombRecipe(EnumHoneyComb.ZINC, BeeMiscItems.ZINC_DUST,
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerBeeMiscCombRecipe(EnumHoneyComb.TITANIUM, BeeMiscItems.TITANIUM_DUST,
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerBeeMiscCombRecipe(EnumHoneyComb.TUNGSTEN, BeeMiscItems.TUNGSTEN_DUST,
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerBeeMiscCombRecipe(EnumHoneyComb.PLATINUM, BeeMiscItems.PLATINUM_DUST,
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerBeeMiscCombRecipe(EnumHoneyComb.NICKEL, BeeMiscItems.NICKEL_DUST,
                0.5F, 0.25F, combs, beeswax, honeyDrop);

        registerOreCombRecipe(EnumHoneyComb.BRONZE, "forge:dusts/bronze",
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerOreCombRecipe(EnumHoneyComb.BRASS, "forge:dusts/brass",
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerOreCombRecipe(EnumHoneyComb.ELECTRUM, "forge:dusts/electrum",
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerOreCombRecipe(EnumHoneyComb.STEEL, "forge:dusts/steel",
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerOreCombRecipe(EnumHoneyComb.INVAR, "forge:dusts/invar",
                0.5F, 0.25F, combs, beeswax, honeyDrop);

        // Gemstone combs.
        registerOreCombRecipe(EnumHoneyComb.LAPIS, "forge:gems/lapis",
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerBeeMiscCombRecipe(EnumHoneyComb.EMERALD, BeeMiscItems.EMERALD_SHARD,
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerBeeMiscCombRecipe(EnumHoneyComb.RUBY, BeeMiscItems.RUBY_SHARD,
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerBeeMiscCombRecipe(EnumHoneyComb.SAPPHIRE, BeeMiscItems.SAPPHIRE_SHARD,
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        registerBeeMiscCombRecipe(EnumHoneyComb.DIAMOND, BeeMiscItems.DIAMOND_SHARD,
                0.5F, 0.25F, combs, beeswax, honeyDrop);
        
     // Dye combs.
        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.RED, 1),
                Map.of(createOverlayStack(ItemRegistration.HONEY_DROP.get(),
                                EnumHoneyDrop.RED.ordinal()), 0.8F,
                        beeswax, 0.8F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.YELLOW, 1),
                Map.of(createOverlayStack(ItemRegistration.HONEY_DROP.get(),
                                EnumHoneyDrop.YELLOW.ordinal()), 0.8F,
                        beeswax, 0.8F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.BLUE, 1),
                Map.of(createOverlayStack(ItemRegistration.HONEY_DROP.get(),
                                EnumHoneyDrop.BLUE.ordinal()), 0.8F,
                        beeswax, 0.8F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.GREEN, 1),
                Map.of(createOverlayStack(ItemRegistration.HONEY_DROP.get(),
                                EnumHoneyDrop.GREEN.ordinal()), 0.8F,
                        beeswax, 0.8F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.BLACK, 1),
                Map.of(createOverlayStack(ItemRegistration.HONEY_DROP.get(),
                                EnumHoneyDrop.BLACK.ordinal()), 0.8F,
                        beeswax, 0.8F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.WHITE, 1),
                Map.of(createOverlayStack(ItemRegistration.HONEY_DROP.get(),
                                EnumHoneyDrop.WHITE.ordinal()), 0.8F,
                        beeswax, 0.8F));

        RecipeManagers.centrifugeManager.addRecipe(20,
                combs.get(EnumHoneyComb.BROWN, 1),
                Map.of(createOverlayStack(ItemRegistration.HONEY_DROP.get(),
                                EnumHoneyDrop.BROWN.ordinal()), 0.8F,
                        beeswax, 0.8F));

        RecipeManagers.centrifugeManager.addRecipe(20, combs.get(EnumHoneyComb.ORANGE, 1),
                Map.of(createOverlayStack(ItemRegistration.HONEY_DROP.get(), EnumHoneyDrop.ORANGE.ordinal()), 0.8F,
                        beeswax, 0.8F,
                        new ItemStack(Items.ORANGE_DYE), 1.0F));

        RecipeManagers.centrifugeManager.addRecipe(20, combs.get(EnumHoneyComb.CYAN, 1),
                Map.of(createOverlayStack(ItemRegistration.HONEY_DROP.get(), EnumHoneyDrop.CYAN.ordinal()), 0.8F,
                        beeswax, 0.8F,
                        new ItemStack(Items.CYAN_DYE), 1.0F));

        RecipeManagers.centrifugeManager.addRecipe(20, combs.get(EnumHoneyComb.PURPLE, 1),
                Map.of(createOverlayStack(ItemRegistration.HONEY_DROP.get(), EnumHoneyDrop.PURPLE.ordinal()), 0.8F,
                        beeswax, 0.8F,
                        new ItemStack(Items.PURPLE_DYE), 1.0F));

        RecipeManagers.centrifugeManager.addRecipe(20, combs.get(EnumHoneyComb.GRAY, 1),
                Map.of(createOverlayStack(ItemRegistration.HONEY_DROP.get(), EnumHoneyDrop.GRAY.ordinal()), 0.8F,
                        beeswax, 0.8F,
                        new ItemStack(Items.GRAY_DYE), 1.0F));

        RecipeManagers.centrifugeManager.addRecipe(20, combs.get(EnumHoneyComb.LIGHTBLUE, 1),
                Map.of(createOverlayStack(ItemRegistration.HONEY_DROP.get(), EnumHoneyDrop.LIGHTBLUE.ordinal()), 0.8F,
                        beeswax, 0.8F,
                        new ItemStack(Items.LIGHT_BLUE_DYE), 1.0F));

        RecipeManagers.centrifugeManager.addRecipe(20, combs.get(EnumHoneyComb.PINK, 1),
                Map.of(createOverlayStack(ItemRegistration.HONEY_DROP.get(), EnumHoneyDrop.PINK.ordinal()), 0.8F,
                        beeswax, 0.8F,
                        new ItemStack(Items.PINK_DYE), 1.0F));

        RecipeManagers.centrifugeManager.addRecipe(20, combs.get(EnumHoneyComb.LIMEGREEN, 1),
                Map.of(createOverlayStack(ItemRegistration.HONEY_DROP.get(), EnumHoneyDrop.LIMEGREEN.ordinal()), 0.8F,
                        beeswax, 0.8F,
                        new ItemStack(Items.LIME_DYE), 1.0F));

        RecipeManagers.centrifugeManager.addRecipe(20, combs.get(EnumHoneyComb.MAGENTA, 1),
                Map.of(createOverlayStack(ItemRegistration.HONEY_DROP.get(), EnumHoneyDrop.MAGENTA.ordinal()), 0.8F,
                        beeswax, 0.8F,
                        new ItemStack(Items.MAGENTA_DYE), 1.0F));

        RecipeManagers.centrifugeManager.addRecipe(20, combs.get(EnumHoneyComb.LIGHTGRAY, 1),
                Map.of(createOverlayStack(ItemRegistration.HONEY_DROP.get(), EnumHoneyDrop.LIGHTGRAY.ordinal()), 0.8F,
                        beeswax, 0.8F,
                        new ItemStack(Items.LIGHT_GRAY_DYE), 1.0F));
        
        registerBeeMiscRecipes();
    }
    
    private static void registerBeeMiscRecipes() {

        ItemStack lapisShard = BeeMiscItems.LAPIS_SHARD.get(1);

        LegacyRecipeRegistry.addShapeless(
        		Constants.MOD_ID + ":lapis_from_shards",
                new ItemStack(Items.LAPIS_LAZULI),
                lapisShard,
                lapisShard,
                lapisShard,
                lapisShard
        );

        for (BeeMiscItems item : BeeMiscItems.values()) {

            if (item.metalString != null) {

                String metal = item.metalString.toLowerCase(Locale.ROOT);

                List<ItemStack> dusts =
                        OreDictUtil.getOres("forge:dusts/" + metal);

                List<ItemStack> ingots =
                        OreDictUtil.getOres("forge:ingots/" + metal);

                ItemStack input = item.get(1);

                if (!dusts.isEmpty()) {

                    LegacyRecipeRegistry.addShapeless(
                    		Constants.MOD_ID + ":" + item.getModelPath() + "_dust",
                            dusts.get(0).copy(),
                            input, input, input, input
                    );

                } else if (!ingots.isEmpty()) {

                    LegacyRecipeRegistry.addShapeless(
                    		Constants.MOD_ID + ":" + item.getModelPath() + "_ingot",
                            ingots.get(0).copy(),
                            input, input, input,
                            input, input, input,
                            input, input, input
                    );

                } else if (item == BeeMiscItems.COAL_DUST) {

                    LegacyRecipeRegistry.addShapeless(
                    		Constants.MOD_ID + ":coal_dust_to_coal",
                            new ItemStack(Items.COAL),
                            input, input, input, input
                    );
                }

            } else if (item.gemString != null) {

                String gem = item.gemString.toLowerCase(Locale.ROOT);

                List<ItemStack> gems =
                        OreDictUtil.getOres("forge:gems/" + gem);

                ItemStack input = item.get(1);

                if (!gems.isEmpty()) {

                    LegacyRecipeRegistry.addShapeless(
                    		Constants.MOD_ID + ":" + item.getModelPath() + "_gem",
                            gems.get(0).copy(),
                            input, input, input,
                            input, input, input,
                            input, input, input
                    );
                }
            }
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)) {

            Item woodGear = ForgeRegistries.ITEMS.getValue(
                    new ResourceLocation("buildcraftcore", "gear_wood")
            );

            ItemStack gear = woodGear != null && woodGear != Items.AIR
                    ? new ItemStack(woodGear)
                    : new ItemStack(Blocks.OAK_PLANKS);

            RecipeManagers.carpenterManager.addRecipe(
                    100,
                    Fluids.FOR_HONEY.getFluid(500),
                    ItemStack.EMPTY,
                    BeeMiscItems.SCENTED_GEAR.get(1),
                    " j ",
                    "bgb",
                    " p ",
                    'j', ItemRegistration.ROYAL_JELLY.get(),
                    'b', ItemRegistration.BEESWAX.get(),
                    'p', ItemRegistration.POLLEN.get(),
                    'g', gear
            );
        }
    }
    
    private static void registerColoredHoneyDropSqueezerRecipe(
            EnumHoneyDrop type,
            FluidStack liquidHoney
    ) {
        ItemStack honeyDrop = createOverlayStack(
                ItemRegistration.HONEY_DROP.get(),
                type.ordinal()
        );

        ItemStack remnant = type.getRemnant();

        if (!remnant.isEmpty()) {
            RecipeManagers.squeezerManager.addRecipe(
                    10,
                    honeyDrop,
                    liquidHoney,
                    remnant,
                    5
            );
        }
    }
    
    private static void registerBeeMiscCombRecipe(
            EnumHoneyComb comb,
            BeeMiscItems product,
            float beeswaxChance,
            float honeyChance,
            ItemHoneyComb combs,
            ItemStack beeswax,
            ItemStack honeyDrop
    ) {
        if (!product.isActive()) {
            comb.setActive(false);
            return;
        }

        comb.setActive(true);

        Map<ItemStack, Float> outputs = new java.util.LinkedHashMap<>();

        outputs.put(beeswax, beeswaxChance);
        outputs.put(honeyDrop, honeyChance);
        outputs.put(product.get(1), 1.0F);

        RecipeManagers.centrifugeManager.addRecipe(
                20,
                combs.get(comb, 1),
                outputs
        );
    }
    
    private static void registerOreCombRecipe(
            EnumHoneyComb comb,
            String oreName,
            float beeswaxChance,
            float honeyChance,
            ItemHoneyComb combs,
            ItemStack beeswax,
            ItemStack honeyDrop
    ) {
        List<ItemStack> products = OreDictUtil.getOres(oreName);

        if (products.isEmpty()) {
            comb.setActive(false);
            return;
        }

        comb.setActive(true);

        Map<ItemStack, Float> outputs = new java.util.LinkedHashMap<>();
        outputs.put(beeswax, beeswaxChance);
        outputs.put(honeyDrop, honeyChance);
        outputs.put(products.get(0).copy(), 1.0F);

        RecipeManagers.centrifugeManager.addRecipe(
                20,
                combs.get(comb, 1),
                outputs
        );
    }
    
    

    private static ItemStack createOverlayStack(
            net.minecraft.world.item.Item item,
            int overlayIndex
    ) {
        ItemStack stack = new ItemStack(item);
        stack.getOrCreateTag().putInt("ForestryOverlay", overlayIndex);
        return stack;
    }

    /*
     * World-save handling
     */

    @Override
    public ISaveEventHandler getSaveEventHandler() {
        return new SaveEventHandlerApiculture();
    }

    /*
     * Packet registration
     */

    @Override
    public IPacketRegistry getPacketRegistry() {
        return new PacketRegistryApiculture();
    }

    /*
     * Loot pool names
     */

    @Override
    public void addLootPoolNames(Set<String> lootPoolNames) {
        lootPoolNames.add("arboretum_apiculture_items");
        lootPoolNames.add("arboretum_apiculture_bees");
    }

    /*
     * End flower rule
     */

    private static class EndFlowerAcceptableRule
            implements IFlowerAcceptableRule {

        @Override
        public boolean isAcceptableFlower(
                BlockState blockState,
                Level level,
                BlockPos pos,
                String flowerType
        ) {
            return level.getBiome(pos).is(BiomeTags.IS_END);
        }
    }
    
    @Override
    public void registerCommands(
            CommandDispatcher<CommandSourceStack> dispatcher
    ) {
        dispatcher.register(
                Commands.literal(Constants.MOD_ID)
                        .then(CommandBee.register())
        );

        dispatcher.register(
                Commands.literal(Constants.MOD_ID)
                        .then(CommandBee.registerAlias())
        );
    }
}