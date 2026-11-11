
package dragonshoard.forestry.arboriculture;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import dragonshoard.forestry.api.arboriculture.EnumForestryWoodType;
import dragonshoard.forestry.api.arboriculture.EnumVanillaWoodType;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.IWoodType;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.core.IArmorNaturalist;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IBlockTranslator;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.recipes.RecipeManagers;
import dragonshoard.forestry.api.storage.ICrateRegistry;
import dragonshoard.forestry.api.storage.StorageManager;

import dragonshoard.forestry.arboriculture.blocks.BlockDefaultLeaves;
import dragonshoard.forestry.arboriculture.genetics.TreeBranchDefinition;
import dragonshoard.forestry.arboriculture.genetics.TreeDefinition;
import dragonshoard.forestry.arboriculture.genetics.TreeFactory;
import dragonshoard.forestry.arboriculture.genetics.TreeMutationFactory;
import dragonshoard.forestry.arboriculture.genetics.TreeRoot;
import dragonshoard.forestry.arboriculture.genetics.TreekeepingMode;
import dragonshoard.forestry.arboriculture.genetics.alleles.AlleleLeafEffects;
import dragonshoard.forestry.arboriculture.network.PacketRegistryArboriculture;
import dragonshoard.forestry.arboriculture.proxy.ProxyArboricultureClient;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.fluids.Fluids;
import dragonshoard.forestry.core.items.ItemFruit;
import dragonshoard.forestry.core.network.IPacketRegistry;
import dragonshoard.forestry.core.recipes.RecipeUtil;

import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.modules.ModuleHelper;

import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;

@ForestryModule(
        containerID = Constants.MOD_ID,
        moduleID = ForestryModuleUids.ARBORICULTURE,
        name = "Arboriculture",
        author = "Binnie & SirSengir",
        url = Constants.URL,
        unlocalizedDescription = "for.module.arboriculture.description",
        lootTable = "arboriculture"
)
public class ModuleArboriculture extends BlankForestryModule {

    public static final List<Block> validFences = new ArrayList<>();

    public static String treekeepingMode = "NORMAL";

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
                RegisterCapabilitiesEvent event) {
            event.register(IArmorNaturalist.class);
        }
    }

    /*
     * API setup
     */

    @Override
    public void setupAPI() {
        TreeManager.treeFactory = new TreeFactory();
        TreeManager.treeMutationFactory = new TreeMutationFactory();

        TreeManager.woodAccess = WoodAccess.getInstance();

        TreeManager.treeRoot = new TreeRoot();

        AlleleManager.alleleRegistry.registerSpeciesRoot(
                TreeManager.treeRoot
        );

        TreeManager.treeRoot.registerTreekeepingMode(TreekeepingMode.easy);
        TreeManager.treeRoot.registerTreekeepingMode(TreekeepingMode.normal);
        TreeManager.treeRoot.registerTreekeepingMode(TreekeepingMode.hard);
        TreeManager.treeRoot.registerTreekeepingMode(TreekeepingMode.hardcore);
        TreeManager.treeRoot.registerTreekeepingMode(TreekeepingMode.insane);
    }

    @Override
    public void disabledSetupAPI() {
        TreeManager.woodAccess = WoodAccess.getInstance();
    }

    /*
     * Items and blocks
     *
     * These are registered centrally through the DeferredRegisters.
     * Do not instantiate old BlockRegistryArboriculture or
     * ItemRegistryArboriculture objects here.
     */

    @Override
    public void registerItemsAndBlocks() {
        // BlockRegistration and ItemRegistration own registration.
    }

    /*
     * Pre-initialization
     */

    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(this);

        // The wood blocks are already registered by WoodAccess.
        // Do not manually register the wood lists a second time.

        // Register custom client models.
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> new ProxyArboricultureClient().initializeModels()
        );

        if (ModuleHelper.isEnabled(ForestryModuleUids.SORTING)) {
            ArboricultureFilterRuleType.init();
        }

        // The old custom command tree still uses the legacy command
        // framework. Its 1.20.1 command registration is handled separately.
    }

    @Override
    public void addLootPoolNames(Set<String> lootPoolNames) {
        lootPoolNames.add("forestry_arboriculture_items");
    }

    /*
     * Initialization
     */

    @Override
    public void doInit() {
        registerAlleles();

        TreeDefinition.initTrees();

        registerErsatzGenomes();

        BlockRegistration.TREE_CHEST.get().init();
    }

    private static void registerAlleles() {
        TreeBranchDefinition.registerAlleles();
        AlleleLeafEffects.registerAlleles();
    }

    /*
     * Crates
     */

    @Override
    public void registerCrates() {
        ICrateRegistry crateRegistry = StorageManager.crateRegistry;

        crateRegistry.registerCrate(ItemFruit.EnumFruit.CHERRY.getStack());
        crateRegistry.registerCrate(ItemFruit.EnumFruit.WALNUT.getStack());
        crateRegistry.registerCrate(ItemFruit.EnumFruit.CHESTNUT.getStack());
        crateRegistry.registerCrate(ItemFruit.EnumFruit.LEMON.getStack());
        crateRegistry.registerCrate(ItemFruit.EnumFruit.PLUM.getStack());
        crateRegistry.registerCrate(ItemFruit.EnumFruit.PAPAYA.getStack());
        crateRegistry.registerCrate(ItemFruit.EnumFruit.DATES.getStack());
    }

    /*
     * Recipes
     */

    @Override
    public void registerRecipes() {
        registerWoodRecipes();
        registerMachineRecipes();
        registerArboricultureRecipes();
    }

    private void registerWoodRecipes() {
        // Logs produce charcoal when smelted.
        for (var log : BlockRegistration.LOGS) {
            RecipeUtil.addSmelting(
                    new ItemStack(log.get()),
                    Items.CHARCOAL,
                    0.15F
            );
        }

        List<IWoodType> allWoodTypes = new ArrayList<>();

        Collections.addAll(
                allWoodTypes,
                EnumForestryWoodType.VALUES
        );

        Collections.addAll(
                allWoodTypes,
                EnumVanillaWoodType.VALUES
        );

        for (IWoodType woodType : allWoodTypes) {
            ItemStack planks = TreeManager.woodAccess.getStack(
                    woodType, WoodBlockKind.PLANKS, false);

            ItemStack logs = TreeManager.woodAccess.getStack(
                    woodType, WoodBlockKind.LOG, false);

            ItemStack slabs = TreeManager.woodAccess.getStack(
                    woodType, WoodBlockKind.SLAB, false);

            ItemStack fences = TreeManager.woodAccess.getStack(
                    woodType, WoodBlockKind.FENCE, false);

            ItemStack fenceGates = TreeManager.woodAccess.getStack(
                    woodType, WoodBlockKind.FENCE_GATE, false);

            ItemStack stairs = TreeManager.woodAccess.getStack(
                    woodType, WoodBlockKind.STAIRS, false);

            ItemStack doors = TreeManager.woodAccess.getStack(
                    woodType, WoodBlockKind.DOOR, false);

            ItemStack fireproofPlanks = TreeManager.woodAccess.getStack(
                    woodType, WoodBlockKind.PLANKS, true);

            ItemStack fireproofLogs = TreeManager.woodAccess.getStack(
                    woodType, WoodBlockKind.LOG, true);

            ItemStack fireproofSlabs = TreeManager.woodAccess.getStack(
                    woodType, WoodBlockKind.SLAB, true);

            ItemStack fireproofFences = TreeManager.woodAccess.getStack(
                    woodType, WoodBlockKind.FENCE, true);

            ItemStack fireproofFenceGates = TreeManager.woodAccess.getStack(
                    woodType, WoodBlockKind.FENCE_GATE, true);

            ItemStack fireproofStairs = TreeManager.woodAccess.getStack(
                    woodType, WoodBlockKind.STAIRS, true);

            ItemStack fireproofDoors = TreeManager.woodAccess.getStack(
                    woodType, WoodBlockKind.DOOR, true);

            String woodName = woodType.getSerializedName();

            if (woodType instanceof EnumForestryWoodType) {
                planks.setCount(4);
                logs.setCount(1);

                RecipeUtil.addShapelessRecipe(
                        "planks_" + woodName,
                        planks.copy(),
                        logs.copy()
                );

                slabs.setCount(6);
                planks.setCount(1);

                RecipeUtil.addRecipe(
                        "slabs_" + woodName,
                        slabs.copy(),
                        "###",
                        '#', planks.copy()
                );

                fences.setCount(3);

                RecipeUtil.addRecipe(
                        "fences_" + woodName,
                        fences.copy(),
                        "#X#",
                        "#X#",
                        '#', planks.copy(),
                        'X', "stickWood"
                );

                fenceGates.setCount(1);

                RecipeUtil.addRecipe(
                        "fence_gates_" + woodName,
                        fenceGates.copy(),
                        "X#X",
                        "X#X",
                        '#', planks.copy(),
                        'X', "stickWood"
                );

                stairs.setCount(4);

                RecipeUtil.addRecipe(
                        "stairs_" + woodName,
                        stairs.copy(),
                        "#  ",
                        "## ",
                        "###",
                        '#', planks.copy()
                );

                doors.setCount(3);

                RecipeUtil.addRecipe(
                        "doors_" + woodName,
                        doors.copy(),
                        "## ",
                        "## ",
                        "## ",
                        '#', planks.copy()
                );
            }

            fireproofPlanks.setCount(4);
            fireproofLogs.setCount(1);

            RecipeUtil.addShapelessRecipe(
                    "fireproof_planks_" + woodName,
                    fireproofPlanks.copy(),
                    fireproofLogs.copy()
            );

            fireproofSlabs.setCount(6);
            fireproofPlanks.setCount(1);

            RecipeUtil.addRecipe(
                    "fireproof_slabs_" + woodName,
                    fireproofSlabs.copy(),
                    "###",
                    '#', fireproofPlanks.copy()
            );

            fireproofFences.setCount(3);

            RecipeUtil.addRecipe(
                    "fireproof_fences_" + woodName,
                    fireproofFences.copy(),
                    "#X#",
                    "#X#",
                    '#', fireproofPlanks.copy(),
                    'X', "stickWood"
            );

            fireproofFenceGates.setCount(1);

            RecipeUtil.addRecipe(
                    "fireproof_fence_gates_" + woodName,
                    fireproofFenceGates.copy(),
                    "X#X",
                    "X#X",
                    '#', fireproofPlanks.copy(),
                    'X', "stickWood"
            );

            fireproofStairs.setCount(4);

            RecipeUtil.addRecipe(
                    "fireproof_stairs_" + woodName,
                    fireproofStairs.copy(),
                    "#  ",
                    "## ",
                    "###",
                    '#', fireproofPlanks.copy()
            );

            fireproofDoors.setCount(3);

            RecipeUtil.addRecipe(
                    "fireproof_doors_" + woodName,
                    fireproofDoors.copy(),
                    "## ",
                    "## ",
                    "## ",
                    '#', fireproofPlanks.copy()
            );

            registerFabricatorWoodRecipes(
                    woodType,
                    logs,
                    fireproofLogs,
                    planks,
                    fireproofPlanks
            );
        }
    }

    private void registerFabricatorWoodRecipes(
            IWoodType woodType,
            ItemStack logs,
            ItemStack fireproofLogs,
            ItemStack planks,
            ItemStack fireproofPlanks) {

        if (!ModuleHelper.allEnabled(
                ForestryModuleUids.FACTORY,
                ForestryModuleUids.APICULTURE)) {
            return;
        }

        var liquidGlass = Fluids.GLASS.getFluid(500);

        if (liquidGlass == null) {
            return;
        }

        logs.setCount(1);
        fireproofLogs.setCount(1);

        RecipeManagers.fabricatorManager.addRecipe(
                ItemStack.EMPTY,
                liquidGlass,
                fireproofLogs.copy(),
                new Object[] {
                        " # ",
                        "#X#",
                        " # ",
                        '#', ItemRegistration.REFRACTORY_WAX.get(),
                        'X', logs.copy()
                }
        );

        planks.setCount(1);
        fireproofPlanks.setCount(5);

        RecipeManagers.fabricatorManager.addRecipe(
                ItemStack.EMPTY,
                liquidGlass,
                fireproofPlanks.copy(),
                new Object[] {
                        "X#X",
                        "#X#",
                        "X#X",
                        '#', ItemRegistration.REFRACTORY_WAX.get(),
                        'X', planks.copy()
                }
        );
    }

    private void registerMachineRecipes() {
        if (!ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)) {
            return;
        }

        int seedOilMultiplier =
                ForestryAPI.activeMode.getIntegerSetting(
                        "squeezer.liquid.seed");

        int juiceMultiplier =
                ForestryAPI.activeMode.getIntegerSetting(
                        "squeezer.liquid.apple");

        int mulchMultiplier =
                ForestryAPI.activeMode.getIntegerSetting(
                        "squeezer.mulch.apple");

        ItemStack mulch =
                new ItemStack(ItemRegistration.MULCH.get());

        var seedOil = Fluids.SEED_OIL.getFluid();
        var juice = Fluids.JUICE.getFluid();

        if (seedOil != null) {
            RecipeManagers.squeezerManager.addRecipe(
                    20,
                    ItemFruit.EnumFruit.CHERRY.getStack(),
                    new net.minecraftforge.fluids.FluidStack(
                            seedOil,
                            5 * seedOilMultiplier
                    ),
                    mulch.copy(),
                    5
            );

            RecipeManagers.squeezerManager.addRecipe(
                    60,
                    ItemFruit.EnumFruit.WALNUT.getStack(),
                    new net.minecraftforge.fluids.FluidStack(
                            seedOil,
                            18 * seedOilMultiplier
                    ),
                    mulch.copy(),
                    5
            );

            RecipeManagers.squeezerManager.addRecipe(
                    70,
                    ItemFruit.EnumFruit.CHESTNUT.getStack(),
                    new net.minecraftforge.fluids.FluidStack(
                            seedOil,
                            22 * seedOilMultiplier
                    ),
                    mulch.copy(),
                    2
            );
        }

        if (juice != null) {
            RecipeManagers.squeezerManager.addRecipe(
                    10,
                    ItemFruit.EnumFruit.LEMON.getStack(),
                    new net.minecraftforge.fluids.FluidStack(
                            juice,
                            juiceMultiplier * 2
                    ),
                    mulch.copy(),
                    (int) Math.floor(mulchMultiplier * 0.5F)
            );

            RecipeManagers.squeezerManager.addRecipe(
                    10,
                    ItemFruit.EnumFruit.PLUM.getStack(),
                    new net.minecraftforge.fluids.FluidStack(
                            juice,
                            (int) Math.floor(juiceMultiplier * 0.5F)
                    ),
                    mulch.copy(),
                    mulchMultiplier * 3
            );

            RecipeManagers.squeezerManager.addRecipe(
                    10,
                    ItemFruit.EnumFruit.PAPAYA.getStack(),
                    new net.minecraftforge.fluids.FluidStack(
                            juice,
                            juiceMultiplier * 3
                    ),
                    mulch.copy(),
                    (int) Math.floor(mulchMultiplier * 0.5F)
            );

            RecipeManagers.squeezerManager.addRecipe(
                    10,
                    ItemFruit.EnumFruit.DATES.getStack(),
                    new net.minecraftforge.fluids.FluidStack(
                            juice,
                            (int) Math.floor(juiceMultiplier * 0.25F)
                    ),
                    mulch.copy(),
                    mulchMultiplier
            );
        }
    }

    private void registerArboricultureRecipes() {
        RecipeUtil.addRecipe(
                "grafter",
                new ItemStack(ItemRegistration.GRAFTER.get()),
                "  B",
                " # ",
                "#  ",
                'B', "ingotBronze",
                '#', "stickWood"
        );

        RecipeUtil.addRecipe(
                "tree_chest",
                BlockRegistration.TREE_CHEST.get(),
                " # ",
                "XYX",
                "XXX",
                '#', "blockGlass",
                'X', "treeSapling",
                'Y', "chestWood"
        );
    }

    /*
     * Vanilla and Forestry tree translators
     */

    private static void registerErsatzGenomes() {
        registerVanillaLeafTranslator(
                Blocks.OAK_LEAVES,
                TreeDefinition.Oak
        );

        registerVanillaLeafTranslator(
                Blocks.SPRUCE_LEAVES,
                TreeDefinition.Spruce
        );

        registerVanillaLeafTranslator(
                Blocks.BIRCH_LEAVES,
                TreeDefinition.Birch
        );

        registerVanillaLeafTranslator(
                Blocks.JUNGLE_LEAVES,
                TreeDefinition.Jungle
        );

        registerVanillaLeafTranslator(
                Blocks.ACACIA_LEAVES,
                TreeDefinition.AcaciaVanilla
        );

        registerVanillaLeafTranslator(
                Blocks.DARK_OAK_LEAVES,
                TreeDefinition.DarkOak
        );

        registerVanillaSaplingTranslator(
                Items.OAK_SAPLING,
                TreeDefinition.Oak
        );

        registerVanillaSaplingTranslator(
                Items.SPRUCE_SAPLING,
                TreeDefinition.Spruce
        );

        registerVanillaSaplingTranslator(
                Items.BIRCH_SAPLING,
                TreeDefinition.Birch
        );

        registerVanillaSaplingTranslator(
                Items.JUNGLE_SAPLING,
                TreeDefinition.Jungle
        );

        registerVanillaSaplingTranslator(
                Items.ACACIA_SAPLING,
                TreeDefinition.AcaciaVanilla
        );

        registerVanillaSaplingTranslator(
                Items.DARK_OAK_SAPLING,
                TreeDefinition.DarkOak
        );

        for (var leavesRegistration : BlockRegistration.LEAVES_DEFAULT) {
            BlockDefaultLeaves leaves = leavesRegistration.get();

            TreeManager.treeRoot.registerTranslator(
                    leaves,
                    new IBlockTranslator<ITree>() {
                        @Override
                        public ITree getIndividualFromObject(BlockState blockState) {
                            TreeDefinition definition =
                                    leaves.getTreeDefinition(blockState);

                            return definition == null
                                    ? null
                                    : definition.getIndividual();
                        }
                    }
            );
        }
    }

    private static void registerVanillaLeafTranslator(
            Block block,
            TreeDefinition treeDefinition) {

        TreeManager.treeRoot.registerTranslator(
                block,
                blockState -> treeDefinition.getIndividual()
        );
    }

    private static void registerVanillaSaplingTranslator(
            net.minecraft.world.item.Item item,
            TreeDefinition treeDefinition) {

        TreeManager.treeRoot.registerTranslator(
                item,
                itemStack -> treeDefinition.getIndividual()
        );
    }

    /*
     * Packet registry
     */

    @Override
    public IPacketRegistry getPacketRegistry() {
        return new PacketRegistryArboriculture();
    }
}
