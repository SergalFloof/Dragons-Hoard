
package dragonshoard.arboretum.core;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.circuits.ChipsetManager;
import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.api.multiblock.MultiblockManager;
import dragonshoard.arboretum.api.recipes.IHygroregulatorManager;
import dragonshoard.arboretum.api.recipes.RecipeManagers;
import dragonshoard.arboretum.api.storage.ICrateRegistry;
import dragonshoard.arboretum.api.storage.StorageManager;
import dragonshoard.arboretum.core.blocks.BlockBogEarth;
import dragonshoard.arboretum.core.blocks.BlockRegistryCore;
import dragonshoard.arboretum.core.circuits.CircuitRegistry;
import dragonshoard.arboretum.core.circuits.SolderManager;
import dragonshoard.arboretum.core.commands.CommandModules;
import dragonshoard.arboretum.core.commands.RootCommand;
import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.fluids.Fluids;
import dragonshoard.arboretum.core.genetics.alleles.AlleleFactory;
import dragonshoard.arboretum.core.genetics.alleles.AlleleRegistry;
import dragonshoard.arboretum.core.items.EnumContainerType;
import dragonshoard.arboretum.core.items.ItemRegistryCore;
import dragonshoard.arboretum.core.items.ItemRegistryFluids;
import dragonshoard.arboretum.core.loot.SetSpeciesNBT;
import dragonshoard.arboretum.core.models.ModelManager;
import dragonshoard.arboretum.core.multiblock.MultiblockLogicFactory;
import dragonshoard.arboretum.core.network.IPacketRegistry;
import dragonshoard.arboretum.core.network.PacketRegistryCore;
import dragonshoard.arboretum.core.owner.GameProfileDataSerializer;
import dragonshoard.arboretum.core.proxy.Proxies;
import dragonshoard.arboretum.core.recipes.HygroregulatorManager;
import dragonshoard.arboretum.core.recipes.RecipeUtil;
import dragonshoard.arboretum.core.utils.ClimateUtil;
import dragonshoard.arboretum.core.utils.ForestryModEnvWarningCallable;
import dragonshoard.arboretum.core.utils.OreDictUtil;
import dragonshoard.arboretum.modules.BlankForestryModule;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.modules.ModuleHelper;
import dragonshoard.arboretum.registration.ItemRegistration;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fluids.FluidStack;

@ForestryModule(
        containerID = Constants.ASSETS,
        moduleID = ForestryModuleUids.CORE,
        name = "Core",
        url = Constants.URL,
        unlocalizedDescription = "for.module.core.description",
        coreModule = true
)
public class ModuleCore extends BlankForestryModule {

    @Nullable
    public static ItemRegistryCore items;

    @Nullable
    private static BlockRegistryCore blocks;

    public static ItemRegistryCore getItems() {
        return Preconditions.checkNotNull(items);
    }

    public static BlockRegistryCore getBlocks() {
        return Preconditions.checkNotNull(blocks);
    }

    @Override
    public boolean canBeDisabled() {
        return false;
    }

    @Override
    public Set<ResourceLocation> getDependencyUids() {
        return Collections.emptySet();
    }

    @Override
    public void setupAPI() {
        ChipsetManager.solderManager = new SolderManager();
        ChipsetManager.circuitRegistry = new CircuitRegistry();

        AlleleRegistry alleleRegistry = new AlleleRegistry();
        AlleleManager.alleleRegistry = alleleRegistry;
        AlleleManager.climateHelper = new ClimateUtil();
        AlleleManager.alleleFactory = new AlleleFactory();
        alleleRegistry.initialize();

    

        MultiblockManager.logicFactory = new MultiblockLogicFactory();

        RecipeManagers.hygroregulatorManager =
                new HygroregulatorManager();
    }

    @Override
    public void registerItemsAndBlocks() {
        // Registry objects are registered through DeferredRegister.
        // Resolve them later, after Forge has processed the registry events.
    }

    public static void initializeRegistries() {
        items = new ItemRegistryCore();
        blocks = new BlockRegistryCore();
    }

    @Override
    public void preInit() {
        GameProfileDataSerializer.register();

        MinecraftForge.EVENT_BUS.register(new ClimateHandlerServer());
    }

    /**
     * Registers this module's Brigadier commands.
     */
    @Override
    public void registerCommands(
            com.mojang.brigadier.CommandDispatcher<
                    net.minecraft.commands.CommandSourceStack> dispatcher) {

        RootCommand.registerCommands(dispatcher);
        CommandModules.registerCommands(dispatcher);
    }

    @Override
    public void doInit() {
        BlockRegistryCore blockRegistry = getBlocks();

        // Register Genesis with the client model manager.
        Proxies.common.registerItem(ItemRegistration.GENESIS.get());

        blockRegistry.analyzer.init();

        ForestryModEnvWarningCallable.register();

        Proxies.common.initRendering();
    }

    @Nullable
    @Override
    public ISaveEventHandler getSaveEventHandler() {
        return new SaveEventHandlerCore();
    }

    @Override
    public void registerCrates() {
        ICrateRegistry crateRegistry = StorageManager.crateRegistry;

        // Forestry items
        ItemRegistryCore itemRegistry = getItems();

        crateRegistry.registerCrate(itemRegistry.peat);
        crateRegistry.registerCrate(itemRegistry.apatite);
        crateRegistry.registerCrate(itemRegistry.fertilizerCompound);
        crateRegistry.registerCrate(itemRegistry.mulch);
        crateRegistry.registerCrate(itemRegistry.phosphor);
        crateRegistry.registerCrate(itemRegistry.ash);
        crateRegistry.registerCrate(OreDictUtil.INGOT_TIN);
        crateRegistry.registerCrate(OreDictUtil.INGOT_COPPER);
        crateRegistry.registerCrate(OreDictUtil.INGOT_BRONZE);

        // Forestry blocks
        BlockRegistryCore blockRegistry = getBlocks();

        crateRegistry.registerCrate(blockRegistry.humus);
        crateRegistry.registerCrate(
                blockRegistry.bogEarth.get(
                        BlockBogEarth.SoilType.BOG_EARTH, 1
                )
        );

        // Vanilla items
        crateRegistry.registerCrate(OreDictUtil.CROP_WHEAT);
        crateRegistry.registerCrate(Items.COOKIE);
        crateRegistry.registerCrate(OreDictUtil.DUST_REDSTONE);
        crateRegistry.registerCrate(Items.LAPIS_LAZULI);
        crateRegistry.registerCrate("sugarcane");
        crateRegistry.registerCrate(Items.CLAY_BALL);
        crateRegistry.registerCrate("dustGlowstone");
        crateRegistry.registerCrate(Items.APPLE);
        crateRegistry.registerCrate(Items.NETHER_WART);
        crateRegistry.registerCrate(Items.CHARCOAL);
        crateRegistry.registerCrate(Items.COAL);
        crateRegistry.registerCrate(Items.WHEAT_SEEDS);
        crateRegistry.registerCrate("cropPotato");
        crateRegistry.registerCrate("cropCarrot");

        // Vanilla logs
        crateRegistry.registerCrate(Blocks.OAK_LOG);
        crateRegistry.registerCrate(Blocks.SPRUCE_LOG);
        crateRegistry.registerCrate(Blocks.BIRCH_LOG);
        crateRegistry.registerCrate(Blocks.JUNGLE_LOG);
        crateRegistry.registerCrate(Blocks.ACACIA_LOG);
        crateRegistry.registerCrate(Blocks.DARK_OAK_LOG);

        // Vanilla blocks
        crateRegistry.registerCrate("cobblestone");
        crateRegistry.registerCrate("dirt");
        crateRegistry.registerCrate(Blocks.COARSE_DIRT);
        crateRegistry.registerCrate("stone");
        crateRegistry.registerCrate("stoneGranite");
        crateRegistry.registerCrate("stoneDiorite");
        crateRegistry.registerCrate("stoneAndesite");
        crateRegistry.registerCrate("blockPrismarine");
        crateRegistry.registerCrate("blockPrismarineBrick");
        crateRegistry.registerCrate("blockPrismarineDark");
        crateRegistry.registerCrate(Blocks.BRICKS);
        crateRegistry.registerCrate("blockCactus");
        crateRegistry.registerCrate(Blocks.SAND);
        crateRegistry.registerCrate(Blocks.RED_SAND);
        crateRegistry.registerCrate("obsidian");
        crateRegistry.registerCrate("netherrack");
        crateRegistry.registerCrate(Blocks.SOUL_SAND);
        crateRegistry.registerCrate(Blocks.SANDSTONE);
        crateRegistry.registerCrate(Blocks.NETHER_BRICKS);
        crateRegistry.registerCrate(Blocks.MYCELIUM);
        crateRegistry.registerCrate("gravel");

        // Vanilla saplings
        crateRegistry.registerCrate(Blocks.OAK_SAPLING);
        crateRegistry.registerCrate(Blocks.SPRUCE_SAPLING);
        crateRegistry.registerCrate(Blocks.BIRCH_SAPLING);
        crateRegistry.registerCrate(Blocks.JUNGLE_SAPLING);
        crateRegistry.registerCrate(Blocks.ACACIA_SAPLING);
        crateRegistry.registerCrate(Blocks.DARK_OAK_SAPLING);
    }

    @Override
    public void registerRecipes() {
        BlockRegistryCore blockRegistry = getBlocks();
        ItemRegistryCore itemRegistry = getItems();
        ItemRegistryFluids fluidItems = ModuleFluids.getItems();

        // Smelting recipes
        RecipeUtil.addSmelting(
                new ItemStack(blockRegistry.resourcesApatite),
                itemRegistry.apatite,
                0.5F
        );

        RecipeUtil.addSmelting(
                new ItemStack(blockRegistry.resourcesCopper),
                itemRegistry.ingotCopper,
                0.5F
        );

        RecipeUtil.addSmelting(
                new ItemStack(blockRegistry.resourcesTin),
                itemRegistry.ingotTin,
                0.5F
        );

        RecipeUtil.addSmelting(
                new ItemStack(itemRegistry.peat),
                itemRegistry.ash,
                0.0F
        );

        // Bronze ingots
        if (Config.isCraftingBronzeEnabled()) {
            ItemStack ingotBronze = itemRegistry.ingotBronze.copy();
            ingotBronze.setCount(4);

            RecipeUtil.addShapelessRecipe(
                    "bronze_ingot",
                    ingotBronze,
                    OreDictUtil.INGOT_TIN,
                    OreDictUtil.INGOT_COPPER,
                    OreDictUtil.INGOT_COPPER,
                    OreDictUtil.INGOT_COPPER
            );
        }

        // Sturdy machine casing
        RecipeUtil.addRecipe(
                "sturdy_casing",
                itemRegistry.sturdyCasing,
                "###",
                "# #",
                "###",
                '#', OreDictUtil.INGOT_BRONZE
        );

        // Tin cans
        int canAmount =
                ForestryAPI.activeMode.getIntegerSetting("recipe.output.can");

        ItemStack canOutput =
                fluidItems.canEmpty.getItemStack(canAmount);

        RecipeUtil.addRecipe(
                "tin_can",
                canOutput,
                " # ",
                "# #",
                '#', OreDictUtil.INGOT_TIN
        );

        // Wax capsules
        int capsuleAmount =
                ForestryAPI.activeMode.getIntegerSetting(
                        "recipe.output.capsule"
                );

        if (capsuleAmount > 0) {
            ItemStack capsule =
                    fluidItems.waxCapsuleEmpty.getItemStack(capsuleAmount);

            RecipeUtil.addRecipe(
                    "wax_capsule",
                    capsule,
                    "###",
                    '#', itemRegistry.beeswax
            );
        }

        // Refractory capsules
        int refractoryAmount =
                ForestryAPI.activeMode.getIntegerSetting(
                        "recipe.output.refractory"
                );

        if (refractoryAmount > 0) {
            ItemStack capsule =
                    fluidItems.refractoryEmpty.getItemStack(
                            refractoryAmount
                    );

            RecipeUtil.addRecipe(
                    "refractory_capsule",
                    capsule,
                    "###",
                    '#', itemRegistry.refractoryWax
            );
        }

        // Gears
        RecipeUtil.addRecipe(
                "gear_bronze",
                itemRegistry.gearBronze,
                " # ",
                "#X#",
                " # ",
                '#', OreDictUtil.INGOT_BRONZE,
                'X', Items.IRON_NUGGET
        );

        RecipeUtil.addRecipe(
                "gear_copper",
                itemRegistry.gearCopper,
                " # ",
                "#X#",
                " # ",
                '#', OreDictUtil.INGOT_COPPER,
                'X', Items.IRON_NUGGET
        );

        RecipeUtil.addRecipe(
                "gear_tin",
                itemRegistry.gearTin,
                " # ",
                "#X#",
                " # ",
                '#', OreDictUtil.INGOT_TIN,
                'X', Items.IRON_NUGGET
        );

        // Survivalist tools
        RecipeUtil.addRecipe(
                "bronze_pickaxe",
                itemRegistry.bronzePickaxe,
                " X ",
                " X ",
                "###",
                '#', OreDictUtil.INGOT_BRONZE,
                'X', OreDictUtil.STICK_WOOD
        );

        RecipeUtil.addRecipe(
                "bronze_shovel",
                itemRegistry.bronzeShovel,
                " X ",
                " X ",
                " # ",
                '#', OreDictUtil.INGOT_BRONZE,
                'X', OreDictUtil.STICK_WOOD
        );

        RecipeUtil.addShapelessRecipe(
                "pickaxe_kit",
                itemRegistry.kitPickaxe,
                itemRegistry.bronzePickaxe,
                itemRegistry.carton
        );

        RecipeUtil.addShapelessRecipe(
                "shovel_kit",
                itemRegistry.kitShovel,
                itemRegistry.bronzeShovel,
                itemRegistry.carton
        );

        // Naturalist's spectacles
        RecipeUtil.addRecipe(
                "spectacles",
                itemRegistry.spectacles,
                " X ",
                "Y Y",
                'X', OreDictUtil.INGOT_BRONZE,
                'Y', OreDictUtil.PANE_GLASS
        );

        // Wrench
        RecipeUtil.addRecipe(
                "wrench",
                itemRegistry.wrench,
                "# #",
                " # ",
                " # ",
                '#', OreDictUtil.INGOT_BRONZE
        );

        // Silk wisp to cobweb
        RecipeUtil.addRecipe(
                "silk_wisp_to_web",
                new ItemStack(Blocks.COBWEB, 4),
                "# #",
                " # ",
                "# #",
                '#', itemRegistry.craftingMaterial.getSilkWisp()
        );

        // Factory module recipes
        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)) {
            // Portable analyzer
            RecipeManagers.carpenterManager.addRecipe(
                    100,
                    new FluidStack(
                            net.minecraft.world.level.material.Fluids.WATER,
                            2000
                    ),
                    ItemStack.EMPTY,
                    itemRegistry.portableAlyzer.getItemStack(),
                    "X#X",
                    "X#X",
                    "RDR",
                    '#', OreDictUtil.PANE_GLASS,
                    'X', OreDictUtil.INGOT_TIN,
                    'R', OreDictUtil.DUST_REDSTONE,
                    'D', OreDictUtil.GEM_DIAMOND
            );

            // Camouflaged paneling
            FluidStack biomass = Fluids.BIOMASS.getFluid(150);

            if (biomass != null) {
                RecipeManagers.squeezerManager.addRecipe(
                        8,
                        itemRegistry.craftingMaterial.getCamouflagedPaneling(1),
                        biomass
                );
            }
        } else {
            // Portable analyzer
            RecipeUtil.addRecipe(
                    "portable_alyzer",
                    itemRegistry.portableAlyzer.getItemStack(),
                    "X#X",
                    "X#X",
                    "RDR",
                    '#', OreDictUtil.PANE_GLASS,
                    'X', OreDictUtil.INGOT_TIN,
                    'R', OreDictUtil.DUST_REDSTONE,
                    'D', OreDictUtil.GEM_DIAMOND
            );

            if (Fluids.BIOMASS.getFluid() != null) {
                RecipeUtil.addShapelessRecipe(
                        "camouflaged_paneling",
                        fluidItems.getContainer(
                                EnumContainerType.CAPSULE,
                                Fluids.BIOMASS
                        ),
                        itemRegistry.craftingMaterial.getCamouflagedPaneling(1)
                );
            }
        }

        // Analyzer
        RecipeUtil.addRecipe(
                "analyzer",
                blockRegistry.analyzer,
                "XTX",
                " Y ",
                "X X",
                'Y', itemRegistry.sturdyCasing,
                'T', itemRegistry.portableAlyzer,
                'X', OreDictUtil.INGOT_BRONZE
        );

        // Manure and fertilizer
        int compostWheatAmount =
                ForestryAPI.activeMode.getIntegerSetting(
                        "recipe.output.compost.wheat"
                );

        if (compostWheatAmount > 0) {
            ItemStack compost =
                    itemRegistry.compost.getItemStack(compostWheatAmount);

            RecipeUtil.addRecipe(
                    "wheat_to_compost",
                    compost,
                    " X ",
                    "X#X",
                    " X ",
                    '#', Blocks.DIRT,
                    'X', OreDictUtil.CROP_WHEAT
            );
        }

        int compostAshAmount =
                ForestryAPI.activeMode.getIntegerSetting(
                        "recipe.output.compost.ash"
                );

        if (compostAshAmount > 0) {
            ItemStack compost =
                    itemRegistry.compost.getItemStack(compostAshAmount);

            RecipeUtil.addRecipe(
                    "ash_to_compost",
                    compost,
                    " X ",
                    "X#X",
                    " X ",
                    '#', Blocks.DIRT,
                    'X', OreDictUtil.DUST_ASH
            );
        }

        int fertilizerApatiteAmount =
                ForestryAPI.activeMode.getIntegerSetting(
                        "recipe.output.fertilizer.apatite"
                );

        if (fertilizerApatiteAmount > 0) {
            ItemStack fertilizer =
                    itemRegistry.fertilizerCompound.getItemStack(
                            fertilizerApatiteAmount
                    );

            RecipeUtil.addRecipe(
                    "sand_to_fertilizer",
                    fertilizer,
                    " # ",
                    " X ",
                    " # ",
                    '#', OreDictUtil.SAND,
                    'X', OreDictUtil.GEM_APATITE
            );
        }

        int fertilizerAshAmount =
                ForestryAPI.activeMode.getIntegerSetting(
                        "recipe.output.fertilizer.ash"
                );

        if (fertilizerAshAmount > 0) {
            ItemStack fertilizer =
                    itemRegistry.fertilizerCompound.getItemStack(
                            fertilizerAshAmount
                    );

            RecipeUtil.addRecipe(
                    "ash_to_fertilizer",
                    fertilizer,
                    "###",
                    "#X#",
                    "###",
                    '#', OreDictUtil.DUST_ASH,
                    'X', OreDictUtil.GEM_APATITE
            );
        }

        // Humus
        int humusCompostAmount =
                ForestryAPI.activeMode.getIntegerSetting(
                        "recipe.output.humus.compost"
                );

        if (humusCompostAmount > 0) {
            ItemStack humus =
                    new ItemStack(blockRegistry.humus, humusCompostAmount);

            RecipeUtil.addRecipe(
                    "compost_humus",
                    humus,
                    "###",
                    "#X#",
                    "###",
                    '#', Blocks.DIRT,
                    'X', itemRegistry.compost
            );
        }

        int humusFertilizerAmount =
                ForestryAPI.activeMode.getIntegerSetting(
                        "recipe.output.humus.fertilizer"
                );

        if (humusFertilizerAmount > 0) {
            ItemStack humus =
                    new ItemStack(blockRegistry.humus, humusFertilizerAmount);

            RecipeUtil.addRecipe(
                    "fertilizer_humus",
                    humus,
                    "###",
                    "#X#",
                    "###",
                    '#', Blocks.DIRT,
                    'X', itemRegistry.fertilizerCompound
            );
        }

        // Bog earth
        int bogEarthBucketAmount =
                ForestryAPI.activeMode.getIntegerSetting(
                        "recipe.output.bogearth.bucket"
                );

        if (bogEarthBucketAmount > 0) {
            ItemStack bogEarth = blockRegistry.bogEarth.get(
                    BlockBogEarth.SoilType.BOG_EARTH,
                    bogEarthBucketAmount
            );

            RecipeUtil.addRecipe(
                    "bucket_bog_earth",
                    bogEarth,
                    "#Y#",
                    "YXY",
                    "#Y#",
                    '#', Blocks.DIRT,
                    'X', Items.WATER_BUCKET,
                    'Y', OreDictUtil.SAND
            );
        }

        int bogEarthCanAmount =
                ForestryAPI.activeMode.getIntegerSetting(
                        "recipe.output.bogearth.can"
                );

        if (bogEarthCanAmount > 0) {
            ItemStack bogEarth = blockRegistry.bogEarth.get(
                    BlockBogEarth.SoilType.BOG_EARTH,
                    bogEarthCanAmount
            );

            ItemStack canWater = fluidItems.getContainer(
                    EnumContainerType.CAN,
                    net.minecraft.world.level.material.Fluids.WATER
            );

            ItemStack capsuleWater = fluidItems.getContainer(
                    EnumContainerType.CAPSULE,
                    net.minecraft.world.level.material.Fluids.WATER
            );

            ItemStack refractoryWater = fluidItems.getContainer(
                    EnumContainerType.REFRACTORY,
                    net.minecraft.world.level.material.Fluids.WATER
            );

            RecipeUtil.addRecipe(
                    "can_bog_earth",
                    bogEarth,
                    "#Y#",
                    "YXY",
                    "#Y#",
                    '#', Blocks.DIRT,
                    'X', canWater,
                    'Y', OreDictUtil.SAND
            );

            RecipeUtil.addRecipe(
                    "capsule_bog_earth",
                    bogEarth,
                    "#Y#",
                    "YXY",
                    "#Y#",
                    '#', Blocks.DIRT,
                    'X', capsuleWater,
                    'Y', OreDictUtil.SAND
            );

            RecipeUtil.addRecipe(
                    "refractory_capsule_bog_earth",
                    bogEarth,
                    "#Y#",
                    "YXY",
                    "#Y#",
                    '#', Blocks.DIRT,
                    'X', refractoryWater,
                    'Y', OreDictUtil.SAND
            );
        }

        // Crafting material
        RecipeUtil.addRecipe(
                "silk_to_string",
                new ItemStack(Items.STRING),
                "#",
                "#",
                "#",
                '#', itemRegistry.craftingMaterial.getSilkWisp()
        );

        // Pipette
        RecipeUtil.addRecipe(
                "pipette",
                itemRegistry.pipette,
                "  #",
                " X ",
                "X  ",
                'X', OreDictUtil.PANE_GLASS,
                '#', OreDictUtil.BLOCK_WOOL
        );

        // Storage blocks
        RecipeUtil.addRecipe(
                "apatite_block",
                blockRegistry.resourceStorageApatite,
                "###",
                "###",
                "###",
                '#', OreDictUtil.GEM_APATITE
        );

        RecipeUtil.addShapelessRecipe(
                "block_to_apatite",
                new ItemStack(itemRegistry.apatite, 9),
                OreDictUtil.BLOCK_APATITE
        );

        RecipeUtil.addRecipe(
                "copper_block",
                blockRegistry.resourceStorageCopper,
                "###",
                "###",
                "###",
                '#', OreDictUtil.INGOT_COPPER
        );

        ItemStack ingotCopper = itemRegistry.ingotCopper.copy();
        ingotCopper.setCount(9);

        RecipeUtil.addShapelessRecipe(
                "block_to_copper",
                ingotCopper,
                OreDictUtil.BLOCK_COPPER
        );

        RecipeUtil.addRecipe(
                "tin_block",
                blockRegistry.resourceStorageTin,
                "###",
                "###",
                "###",
                '#', OreDictUtil.INGOT_TIN
        );

        ItemStack ingotTin = itemRegistry.ingotTin.copy();
        ingotTin.setCount(9);

        RecipeUtil.addShapelessRecipe(
                "block_to_tin",
                ingotTin,
                OreDictUtil.BLOCK_TIN
        );

        RecipeUtil.addRecipe(
                "bronze_block",
                blockRegistry.resourceStorageBronze,
                "###",
                "###",
                "###",
                '#', OreDictUtil.INGOT_BRONZE
        );

        ItemStack ingotBronze = itemRegistry.ingotBronze.copy();
        ingotBronze.setCount(9);

        RecipeUtil.addShapelessRecipe(
                "block_to_bronze",
                ingotBronze,
                OreDictUtil.BLOCK_BRONZE
        );

        if (!ModuleHelper.isEnabled(ForestryModuleUids.CHARCOAL)) {
            RecipeUtil.addSmelting(
                    new ItemStack(itemRegistry.ash, 2),
                    new ItemStack(Items.CHARCOAL),
                    0.15F
            );
        }

        // Ash brick
        RecipeUtil.addRecipe(
                "ash_brick",
                blockRegistry.ashBrick,
                "A#A",
                "# #",
                "A#A",
                '#', Items.BRICK,
                'A', OreDictUtil.DUST_ASH
        );

        RecipeUtil.addRecipe(
                "ash_stairs",
                blockRegistry.ashStairs,
                true,
                "#  ",
                "## ",
                "###",
                '#', Items.BRICK
        );

        // Alternate recipes
        if (!ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)) {
            RecipeManagers.centrifugeManager.addRecipe(
                    5,
                    new ItemStack(Items.STRING),
                    java.util.Map.of(
                            itemRegistry.craftingMaterial.getSilkWisp(),
                            0.15F
                    )
            );
        }

        // Hygroregulator recipes
        IHygroregulatorManager hygroManager =
                RecipeManagers.hygroregulatorManager;

        if (hygroManager != null) {
            hygroManager.addRecipe(
                    new FluidStack(
                            net.minecraft.world.level.material.Fluids.WATER,
                            1
                    ),
                    1,
                    -0.005F,
                    0.01F
            );

            hygroManager.addRecipe(
                    new FluidStack(
                            net.minecraft.world.level.material.Fluids.LAVA,
                            1
                    ),
                    10,
                    0.005F,
                    -0.01F
            );

            FluidStack ice = Fluids.ICE.getFluid(1);

            if (ice != null) {
                hygroManager.addRecipe(
                        ice,
                        10,
                        -0.01F,
                        0.02F
                );
            }
        }
    }

    @Nullable
    @Override
    public IPacketRegistry getPacketRegistry() {
        return new PacketRegistryCore();
    }

    @Nullable
    @Override
    public IPickupHandler getPickupHandler() {
        return new PickupHandlerCore();
    }

    /**
     * Registers the research note as a hidden item for integrations that
     * still query Forestry's hidden-item list.
     */
    public void getHiddenItems(List<ItemStack> hiddenItems) {
        hiddenItems.add(new ItemStack(getItems().researchNote));
    }

    /**
     * Client-only model events use the MOD event bus in 1.20.1.
     */
    @Mod.EventBusSubscriber(
            modid = Constants.MOD_ID,
            bus = Mod.EventBusSubscriber.Bus.MOD,
            value = Dist.CLIENT
    )
    public static final class ClientEvents {

        private ClientEvents() {
        }

        @SubscribeEvent
        @OnlyIn(Dist.CLIENT)
        public static void onBakeModels(
                ModelEvent.ModifyBakingResult event) {
            ModelManager.getInstance().onBakeModels(event);
        }
    }
}
