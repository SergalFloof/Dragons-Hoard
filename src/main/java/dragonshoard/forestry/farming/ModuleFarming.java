
package dragonshoard.forestry.farming;

import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.BeetrootBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.DistExecutor;

import dragonshoard.forestry.api.arboriculture.EnumGermlingType;
import dragonshoard.forestry.api.arboriculture.IFruitProvider;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.ITreeRoot;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.circuits.ChipsetManager;
import dragonshoard.forestry.api.circuits.CircuitSocketType;
import dragonshoard.forestry.api.circuits.ICircuitLayout;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.farming.IFarmProperties;
import dragonshoard.forestry.api.farming.IFarmRegistry;
import dragonshoard.forestry.api.modules.ForestryModule;

import dragonshoard.forestry.arboriculture.genetics.alleles.AlleleFruits;
import dragonshoard.forestry.core.ModuleCore;
import dragonshoard.forestry.core.blocks.BlockBogEarth;
import dragonshoard.forestry.core.blocks.BlockRegistryCore;
import dragonshoard.forestry.core.circuits.CircuitLayout;
import dragonshoard.forestry.core.circuits.Circuits;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.items.EnumElectronTube;
import dragonshoard.forestry.core.items.ItemRegistryCore;
import dragonshoard.forestry.core.recipes.RecipeUtil;
import dragonshoard.forestry.core.tiles.TileUtil;
import dragonshoard.forestry.core.utils.OreDictUtil;

import dragonshoard.forestry.farming.blocks.BlockMushroom;
import dragonshoard.forestry.farming.blocks.EnumFarmBlockType;
import dragonshoard.forestry.farming.circuits.CircuitFarmLogic;
import dragonshoard.forestry.farming.logic.FarmLogicArboreal;
import dragonshoard.forestry.farming.logic.FarmLogicCocoa;
import dragonshoard.forestry.farming.logic.FarmLogicCrops;
import dragonshoard.forestry.farming.logic.FarmLogicEnder;
import dragonshoard.forestry.farming.logic.FarmLogicGourd;
import dragonshoard.forestry.farming.logic.FarmLogicInfernal;
import dragonshoard.forestry.farming.logic.FarmLogicMushroom;
import dragonshoard.forestry.farming.logic.FarmLogicOrchard;
import dragonshoard.forestry.farming.logic.FarmLogicPeat;
import dragonshoard.forestry.farming.logic.FarmLogicReeds;
import dragonshoard.forestry.farming.logic.FarmLogicSucculent;
import dragonshoard.forestry.farming.logic.ForestryFarmIdentifier;
import dragonshoard.forestry.farming.logic.farmables.FarmableAgingCrop;
import dragonshoard.forestry.farming.logic.farmables.FarmableChorus;
import dragonshoard.forestry.farming.logic.farmables.FarmableGE;
import dragonshoard.forestry.farming.logic.farmables.FarmableGourd;
import dragonshoard.forestry.farming.logic.farmables.FarmableStacked;
import dragonshoard.forestry.farming.logic.farmables.FarmableVanillaMushroom;
import dragonshoard.forestry.farming.logic.farmables.FarmableVanillaSapling;
import dragonshoard.forestry.farming.models.EnumFarmBlockTexture;
import dragonshoard.forestry.farming.proxy.ProxyFarming;
import dragonshoard.forestry.farming.proxy.ProxyFarmingClient;
import dragonshoard.forestry.farming.tiles.TileFarmControl;
import dragonshoard.forestry.farming.tiles.TileFarmGearbox;
import dragonshoard.forestry.farming.tiles.TileFarmHatch;
import dragonshoard.forestry.farming.tiles.TileFarmPlain;
import dragonshoard.forestry.farming.tiles.TileFarmValve;
import dragonshoard.forestry.farming.triggers.FarmingTriggers;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.modules.ModuleHelper;
import dragonshoard.forestry.registration.BlockRegistration;

@ForestryModule(
        containerID = Constants.MOD_ID,
        moduleID = ForestryModuleUids.FARMING,
        name = "Farming",
        author = "SirSengir",
        url = Constants.URL,
        unlocalizedDescription = "for.module.farming.description"
)
public class ModuleFarming extends BlankForestryModule {

    public static final ProxyFarming proxy = DistExecutor.safeRunForDist(
            () -> ProxyFarmingClient::new,
            () -> ProxyFarming::new
    );

    @Override
    public void setupAPI() {
        ForestryAPI.farmRegistry = FarmRegistry.getInstance();
    }

    @Override
    public void disabledSetupAPI() {
        ForestryAPI.farmRegistry = new DummyFarmRegistry();
    }

    @Override
    public void preInit() {
        ItemRegistryCore coreItems = ModuleCore.getItems();

        MinecraftForge.EVENT_BUS.register(this);

        IFarmRegistry registry = ForestryAPI.farmRegistry;

        registry.registerFarmables(
                ForestryFarmIdentifier.ARBOREAL,
                new FarmableVanillaSapling()
        );

        if (ModuleHelper.isEnabled(ForestryModuleUids.ARBORICULTURE)) {
            registry.registerFarmables(
                    ForestryFarmIdentifier.ARBOREAL,
                    new FarmableGE()
            );
        }

        registry.registerFarmables(
                ForestryFarmIdentifier.CROPS,
                new FarmableAgingCrop(
                        new ItemStack(Items.WHEAT_SEEDS),
                        Blocks.WHEAT,
                        new ItemStack(Items.WHEAT),
                        CropBlock.AGE,
                        7,
                        0
                ),
                new FarmableAgingCrop(
                        new ItemStack(Items.POTATO),
                        Blocks.POTATOES,
                        new ItemStack(Items.POTATO),
                        CropBlock.AGE,
                        7,
                        0
                ),
                new FarmableAgingCrop(
                        new ItemStack(Items.CARROT),
                        Blocks.CARROTS,
                        new ItemStack(Items.CARROT),
                        CropBlock.AGE,
                        7,
                        0
                ),
                new FarmableAgingCrop(
                        new ItemStack(Items.BEETROOT_SEEDS),
                        Blocks.BEETROOTS,
                        new ItemStack(Items.BEETROOT),
                        BeetrootBlock.AGE,
                        3,
                        0
                )
        );

        BlockState plantedBrownMushroom =
                BlockRegistration.MUSHROOM.get().defaultBlockState()
                        .setValue(
                                BlockMushroom.VARIANT,
                                BlockMushroom.MushroomType.BROWN
                        );

        registry.registerFarmables(
                ForestryFarmIdentifier.SHROOM,
                new FarmableVanillaMushroom(
                        new ItemStack(Blocks.BROWN_MUSHROOM),
                        plantedBrownMushroom,
                        Blocks.BROWN_MUSHROOM_BLOCK
                )
        );

        BlockState plantedRedMushroom =
                BlockRegistration.MUSHROOM.get().defaultBlockState()
                        .setValue(
                                BlockMushroom.VARIANT,
                                BlockMushroom.MushroomType.RED
                        );

        registry.registerFarmables(
                ForestryFarmIdentifier.SHROOM,
                new FarmableVanillaMushroom(
                        new ItemStack(Blocks.RED_MUSHROOM),
                        plantedRedMushroom,
                        Blocks.RED_MUSHROOM_BLOCK
                )
        );

        registry.registerFarmables(
                ForestryFarmIdentifier.GOURD,
                new FarmableGourd(
                        new ItemStack(Items.PUMPKIN_SEEDS),
                        Blocks.PUMPKIN_STEM,
                        Blocks.PUMPKIN
                )
        );

        registry.registerFarmables(
                ForestryFarmIdentifier.GOURD,
                new FarmableGourd(
                        new ItemStack(Items.MELON_SEEDS),
                        Blocks.MELON_STEM,
                        Blocks.MELON
                )
        );

        registry.registerFarmables(
                ForestryFarmIdentifier.INFERNAL,
                new FarmableAgingCrop(
                        new ItemStack(Items.NETHER_WART),
                        Blocks.NETHER_WART,
                        NetherWartBlock.AGE,
                        3
                )
        );

        registry.registerFarmables(
                ForestryFarmIdentifier.POALES,
                new FarmableStacked(
                        new ItemStack(Items.SUGAR_CANE),
                        Blocks.SUGAR_CANE,
                        3
                )
        );

        registry.registerFarmables(
                ForestryFarmIdentifier.SUCCULENTES,
                new FarmableStacked(
                        new ItemStack(Blocks.CACTUS),
                        Blocks.CACTUS,
                        3
                )
        );

        registry.registerFarmables(
                ForestryFarmIdentifier.ENDER,
                FarmableChorus.INSTANCE
        );

        // Forestry fertilizer.
        registry.registerFertilizer(
                new ItemStack(coreItems.fertilizerCompound),
                500
        );

        proxy.initializeModels();

        ICircuitLayout layoutManaged =
                new CircuitLayout("farms.managed", CircuitSocketType.FARM);

        ChipsetManager.circuitRegistry.registerLayout(layoutManaged);

        ICircuitLayout layoutManual =
                new CircuitLayout("farms.manual", CircuitSocketType.FARM);

        ChipsetManager.circuitRegistry.registerLayout(layoutManual);
    }

    @Override
    public void registerTriggers() {
        FarmingTriggers.initialize();
    }

    @Override
    public void doInit() {
        // TODO: Load the fertilizer configuration through the ForgeConfigSpec.
        // The legacy LocalizedConfiguration file API is no longer available.

        TileUtil.registerTile(TileFarmPlain.class, "farm");
        TileUtil.registerTile(TileFarmGearbox.class, "farm_gearbox");
        TileUtil.registerTile(TileFarmHatch.class, "farm_hatch");
        TileUtil.registerTile(TileFarmValve.class, "farm_valve");
        TileUtil.registerTile(TileFarmControl.class, "farm_control");

        IFarmRegistry registry = FarmRegistry.getInstance();

        BlockRegistryCore coreBlocks = ModuleCore.getBlocks();
        ItemRegistryCore coreItems = ModuleCore.getItems();

        IFarmProperties arborealFarm =
                registry.registerLogic(
                        ForestryFarmIdentifier.ARBOREAL,
                        FarmLogicArboreal::new
                );

        IFarmProperties cropsFarm =
                registry.registerLogic(
                        ForestryFarmIdentifier.CROPS,
                        FarmLogicCrops::new
                );

        IFarmProperties mushroomFarm =
                registry.registerLogic(
                        ForestryFarmIdentifier.SHROOM,
                        FarmLogicMushroom::new
                );

        IFarmProperties succulentFarm =
                registry.registerLogic(
                        ForestryFarmIdentifier.SUCCULENTES,
                        FarmLogicSucculent::new
                );

        IFarmProperties peatFarm =
                registry.registerLogic(
                        ForestryFarmIdentifier.PEAT,
                        FarmLogicPeat::new
                );

        IFarmProperties infernalFarm =
                registry.registerLogic(
                        ForestryFarmIdentifier.INFERNAL,
                        FarmLogicInfernal::new
                );

        IFarmProperties poalesFarm =
                registry.registerLogic(
                        ForestryFarmIdentifier.POALES,
                        FarmLogicReeds::new
                );

        IFarmProperties orchardFarm =
                registry.registerLogic(
                        ForestryFarmIdentifier.ORCHARD,
                        FarmLogicOrchard::new
                );

        IFarmProperties gourdFarm =
                registry.registerLogic(
                        ForestryFarmIdentifier.GOURD,
                        FarmLogicGourd::new
                );

        IFarmProperties cocoaFarm =
                registry.registerLogic(
                        ForestryFarmIdentifier.COCOA,
                        FarmLogicCocoa::new
                );

        IFarmProperties enderFarm =
                registry.registerLogic(
                        ForestryFarmIdentifier.ENDER,
                        FarmLogicEnder::new
                );

        Circuits.farmArborealManaged =
                new CircuitFarmLogic("managedArboreal", arborealFarm, false);

        Circuits.farmArborealManual =
                new CircuitFarmLogic("manualArboreal", arborealFarm, true);

        arborealFarm.registerSoil(
                new ItemStack(Blocks.DIRT),
                coreBlocks.humus.defaultBlockState()
        );

        arborealFarm.registerSoil(
                new ItemStack(coreBlocks.humus),
                coreBlocks.humus.defaultBlockState()
        );

        arborealFarm.addProducts(new ItemStack(Blocks.SAND));

        Circuits.farmShroomManaged =
                new CircuitFarmLogic("managedShroom", mushroomFarm, false);

        Circuits.farmShroomManual =
                new CircuitFarmLogic("manualShroom", mushroomFarm, true);

        mushroomFarm.registerSoil(
                new ItemStack(Blocks.MYCELIUM),
                Blocks.MYCELIUM.defaultBlockState()
        );

        mushroomFarm.registerSoil(
                new ItemStack(Blocks.PODZOL),
                Blocks.PODZOL.defaultBlockState(),
                true
        );

        Circuits.farmPeatManaged =
                new CircuitFarmLogic("managedPeat", peatFarm, false);

        Circuits.farmPeatManual =
                new CircuitFarmLogic("manualPeat", peatFarm, true);

        peatFarm.registerSoil(
                coreBlocks.bogEarth.get(BlockBogEarth.SoilType.BOG_EARTH, 1),
                coreBlocks.bogEarth.defaultBlockState()
        );

        peatFarm.addProducts(
                new ItemStack(coreItems.peat),
                new ItemStack(Blocks.DIRT)
        );

        Circuits.farmCropsManaged =
                new CircuitFarmLogic("managedCrops", cropsFarm, false);

        Circuits.farmCropsManual =
                new CircuitFarmLogic("manualCrops", cropsFarm, true);

        cropsFarm.registerSoil(
                new ItemStack(Blocks.DIRT),
                Blocks.FARMLAND.defaultBlockState()
        );

        cropsFarm.registerFarmables("farmWheat");

        Circuits.farmInfernalManaged =
                new CircuitFarmLogic("managedInfernal", infernalFarm, false);

        Circuits.farmInfernalManual =
                new CircuitFarmLogic("manualInfernal", infernalFarm, true);

        infernalFarm.registerSoil(
                new ItemStack(Blocks.SOUL_SAND),
                Blocks.SOUL_SAND.defaultBlockState()
        );

        Circuits.farmOrchardManaged =
                new CircuitFarmLogic("managedOrchard", orchardFarm, false);

        Circuits.farmOrchardManual =
                new CircuitFarmLogic("manualOrchard", orchardFarm, true);

        Circuits.farmSucculentManaged =
                new CircuitFarmLogic("managedSucculent", succulentFarm, false);

        Circuits.farmSucculentManual =
                new CircuitFarmLogic("manualSucculent", succulentFarm, true);

        succulentFarm.registerSoil(
                new ItemStack(Blocks.SAND),
                Blocks.SAND.defaultBlockState(),
                true
        );

        Circuits.farmPoalesManaged =
                new CircuitFarmLogic("managedPoales", poalesFarm, false);

        Circuits.farmPoalesManual =
                new CircuitFarmLogic("manualPoales", poalesFarm, true);

        poalesFarm.registerSoil(
                new ItemStack(Blocks.SAND),
                Blocks.SAND.defaultBlockState(),
                true
        );

        poalesFarm.registerSoil(
                new ItemStack(Blocks.DIRT),
                Blocks.DIRT.defaultBlockState(),
                false
        );

        Circuits.farmGourdManaged =
                new CircuitFarmLogic("managedGourd", gourdFarm, false);

        Circuits.farmGourdManual =
                new CircuitFarmLogic("manualGourd", gourdFarm, true);

        gourdFarm.registerSoil(
                new ItemStack(Blocks.DIRT),
                Blocks.FARMLAND.defaultBlockState()
        );

        Circuits.farmCocoaManaged =
                new CircuitFarmLogic("managedCocoa", cocoaFarm, false);

        Circuits.farmCocoaManual =
                new CircuitFarmLogic("manualCocoa", cocoaFarm, true);

        cocoaFarm.registerSoil(
                new ItemStack(Blocks.JUNGLE_LOG),
                Blocks.JUNGLE_LOG.defaultBlockState()
        );

        cocoaFarm.addGermlings(new ItemStack(Items.COCOA_BEANS));
        cocoaFarm.addProducts(new ItemStack(Items.COCOA_BEANS));

        Circuits.farmEnderManaged =
                new CircuitFarmLogic("managedEnder", enderFarm, false);

        Circuits.farmEnderManual =
                new CircuitFarmLogic("manualEnder", enderFarm, true);

        enderFarm.registerSoil(
                new ItemStack(Blocks.END_STONE),
                Blocks.END_STONE.defaultBlockState()
        );
    }

    @Override
    public void registerRecipes() {
        ItemRegistryCore coreItems = ModuleCore.getItems();

        for (EnumFarmBlockTexture block : EnumFarmBlockTexture.values()) {
            ItemStack basic = createFarmStack(EnumFarmBlockType.PLAIN, block);
            ItemStack gearbox = createFarmStack(EnumFarmBlockType.GEARBOX, block);
            ItemStack hatch = createFarmStack(EnumFarmBlockType.HATCH, block);
            ItemStack valve = createFarmStack(EnumFarmBlockType.VALVE, block);
            ItemStack control = createFarmStack(EnumFarmBlockType.CONTROL, block);

            RecipeUtil.addRecipe(
                    "farm_basic_" + block.getUid(),
                    basic,
                    "   ",
                    "C#C",
                    "STS",
                    '#', block.getBase(),
                    'S', new ItemStack[] {
                            new ItemStack(Items.OAK_SLAB),
                            new ItemStack(Items.SPRUCE_SLAB),
                            new ItemStack(Items.BIRCH_SLAB),
                            new ItemStack(Items.JUNGLE_SLAB),
                            new ItemStack(Items.ACACIA_SLAB),
                            new ItemStack(Items.DARK_OAK_SLAB),
                            new ItemStack(Items.MANGROVE_SLAB),
                            new ItemStack(Items.CHERRY_SLAB),
                            new ItemStack(Items.BAMBOO_SLAB),
                            new ItemStack(Items.CRIMSON_SLAB),
                            new ItemStack(Items.WARPED_SLAB)
                    },
                    'T', coreItems.tubes.get(EnumElectronTube.TIN, 1),
                    'C', "ingotCopper"
            );

            RecipeUtil.addRecipe(
                    "farm_gearbox_" + block.getUid(),
                    gearbox,
                    " # ",
                    "TTT",
                    '#', basic,
                    'T', "gearTin"
            );

            RecipeUtil.addRecipe(
                    "farm_hatch_" + block.getUid(),
                    hatch,
                    " # ",
                    "TDT",
                    '#', basic,
                    'T', "gearTin",
                    'D', OreDictUtil.TRAPDOOR_WOOD
            );

            RecipeUtil.addRecipe(
                    "farm_valve_" + block.getUid(),
                    valve,
                    " # ",
                    "XTX",
                    '#', basic,
                    'T', "gearTin",
                    'X', "blockGlass"
            );

            RecipeUtil.addRecipe(
                    "farm_control_" + block.getUid(),
                    control,
                    " # ",
                    "XTX",
                    '#', basic,
                    'T', coreItems.tubes.get(EnumElectronTube.GOLD, 1),
                    'X', "dustRedstone"
            );
        }

        ICircuitLayout layoutManaged =
                ChipsetManager.circuitRegistry.getLayout("forestry.farms.managed");

        ICircuitLayout layoutManual =
                ChipsetManager.circuitRegistry.getLayout("forestry.farms.manual");

        ChipsetManager.circuitRegistry.registerDeprecatedCircuitReplacement(
                "managedCereal",
                Circuits.farmCropsManaged
        );

        ChipsetManager.circuitRegistry.registerDeprecatedCircuitReplacement(
                "manualCereal",
                Circuits.farmCropsManual
        );

        ChipsetManager.circuitRegistry.registerDeprecatedCircuitReplacement(
                "managedVegetable",
                Circuits.farmCropsManaged
        );

        ChipsetManager.circuitRegistry.registerDeprecatedCircuitReplacement(
                "manualVegetable",
                Circuits.farmCropsManual
        );

        if (layoutManaged == null || layoutManual == null) {
            return;
        }

        ChipsetManager.solderManager.addRecipe(
                layoutManaged,
                coreItems.tubes.get(EnumElectronTube.GOLD, 1),
                Circuits.farmArborealManaged
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManaged,
                coreItems.tubes.get(EnumElectronTube.COPPER, 1),
                Circuits.farmSucculentManaged
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManaged,
                coreItems.tubes.get(EnumElectronTube.OBSIDIAN, 1),
                Circuits.farmPeatManaged
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManaged,
                coreItems.tubes.get(EnumElectronTube.BRONZE, 1),
                Circuits.farmCropsManaged
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManaged,
                coreItems.tubes.get(EnumElectronTube.BLAZE, 1),
                Circuits.farmInfernalManaged
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManaged,
                coreItems.tubes.get(EnumElectronTube.TIN, 1),
                Circuits.farmPoalesManual
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManaged,
                coreItems.tubes.get(EnumElectronTube.LAPIS, 1),
                Circuits.farmGourdManaged
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManaged,
                coreItems.tubes.get(EnumElectronTube.APATITE, 1),
                Circuits.farmShroomManaged
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManaged,
                coreItems.tubes.get(EnumElectronTube.DIAMOND, 1),
                Circuits.farmCocoaManaged
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManaged,
                coreItems.tubes.get(EnumElectronTube.EMERALD, 1),
                Circuits.farmOrchardManaged
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManaged,
                coreItems.tubes.get(EnumElectronTube.ENDER, 1),
                Circuits.farmEnderManaged
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManual,
                coreItems.tubes.get(EnumElectronTube.GOLD, 1),
                Circuits.farmArborealManual
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManual,
                coreItems.tubes.get(EnumElectronTube.COPPER, 1),
                Circuits.farmSucculentManual
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManual,
                coreItems.tubes.get(EnumElectronTube.OBSIDIAN, 1),
                Circuits.farmPeatManual
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManual,
                coreItems.tubes.get(EnumElectronTube.BRONZE, 1),
                Circuits.farmCropsManual
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManual,
                coreItems.tubes.get(EnumElectronTube.TIN, 1),
                Circuits.farmPoalesManual
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManual,
                coreItems.tubes.get(EnumElectronTube.LAPIS, 1),
                Circuits.farmGourdManual
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManual,
                coreItems.tubes.get(EnumElectronTube.APATITE, 1),
                Circuits.farmShroomManual
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManual,
                coreItems.tubes.get(EnumElectronTube.DIAMOND, 1),
                Circuits.farmCocoaManual
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManual,
                coreItems.tubes.get(EnumElectronTube.EMERALD, 1),
                Circuits.farmOrchardManual
        );

        ChipsetManager.solderManager.addRecipe(
                layoutManual,
                coreItems.tubes.get(EnumElectronTube.ENDER, 1),
                Circuits.farmEnderManual
        );
    }

    private static ItemStack createFarmStack(
            EnumFarmBlockType type,
            EnumFarmBlockTexture texture) {
        ItemStack stack = new ItemStack(BlockRegistration.FARM.get());
        CompoundTag tag = new CompoundTag();
        texture.saveToCompound(tag);
        tag.putInt("Damage", type.ordinal());
        stack.setTag(tag);
        return stack;
    }

    @Override
    public void postInit() {
        IFarmProperties orchardFarm =
                FarmRegistry.getInstance().getProperties(
                        ForestryFarmIdentifier.ORCHARD
                );

        if (orchardFarm == null
                || !ModuleHelper.isEnabled(ForestryModuleUids.ARBORICULTURE)) {
            return;
        }

        ITreeRoot treeRoot = TreeManager.treeRoot;

        if (treeRoot == null) {
            return;
        }

        for (ITree tree : treeRoot.getIndividualTemplates()) {
            IFruitProvider fruitProvider = tree.getGenome().getFruitProvider();

            if (fruitProvider != AlleleFruits.fruitNone.getProvider()) {
                orchardFarm.addGermlings(
                        treeRoot.getMemberStack(tree, EnumGermlingType.SAPLING)
                );

                orchardFarm.addProducts(fruitProvider.getProducts().keySet());
                orchardFarm.addProducts(fruitProvider.getSpecialty().keySet());
            }
        }
    }


    public void getHiddenItems(List<ItemStack> hiddenItems) {
        // The mushroom block is a workaround for the farm and should not
        // be obtainable as a normal item.
        hiddenItems.add(new ItemStack(BlockRegistration.MUSHROOM.get()));
    }



}
