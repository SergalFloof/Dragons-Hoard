
package dragonshoard.binnie.extratrees.modules;

import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.blocks.BlockETDecorativeLeaves;
import dragonshoard.binnie.extratrees.blocks.BlockETDefaultLeaves;
import dragonshoard.binnie.extratrees.blocks.BlockETDefaultLeavesFruit;
import dragonshoard.binnie.extratrees.blocks.decor.BlockMultiFence;
import dragonshoard.binnie.extratrees.blocks.wood.BlockETDoor;
import dragonshoard.binnie.extratrees.blocks.wood.BlockETFence;
import dragonshoard.binnie.extratrees.blocks.wood.BlockETLog;
import dragonshoard.binnie.extratrees.blocks.wood.BlockETPlank;
import dragonshoard.binnie.extratrees.blocks.wood.BlockETSlab;
import dragonshoard.binnie.extratrees.blocks.wood.BlockShrubLog;
import dragonshoard.binnie.extratrees.blocks.wood.ItemBlockETWood;
import dragonshoard.binnie.extratrees.blocks.wood.ItemBlockETWoodDoor;
import dragonshoard.binnie.extratrees.blocks.wood.ItemETSlab;
import dragonshoard.binnie.extratrees.genetics.AlleleETFruitDefinition;
import dragonshoard.binnie.extratrees.genetics.ButterflySpecies;
import dragonshoard.binnie.extratrees.genetics.ETTreeDefinition;
import dragonshoard.binnie.extratrees.genetics.ExtraTreeMutation;
import dragonshoard.binnie.extratrees.items.ExtraTreeLiquid;
import dragonshoard.binnie.extratrees.items.ItemBlockETDecorativeLeaves;
import dragonshoard.binnie.extratrees.wood.EnumETLog;
import dragonshoard.binnie.extratrees.wood.EnumShrubLog;
import dragonshoard.binnie.extratrees.wood.planks.ExtraTreePlanks;
import dragonshoard.binnie.extratrees.wood.planks.ForestryPlanks;
import dragonshoard.binnie.extratrees.wood.planks.VanillaPlanks;

import dragonshoard.forestry.api.arboriculture.CarpentryManager;
import dragonshoard.forestry.api.arboriculture.EnumVanillaWoodType;
import dragonshoard.forestry.api.arboriculture.IAlleleFruit;
import dragonshoard.forestry.api.arboriculture.ITreeRoot;
import dragonshoard.forestry.api.arboriculture.IWoodAccess;
import dragonshoard.forestry.api.arboriculture.IWoodType;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.genetics.AlleleRegisterEvent;
import dragonshoard.forestry.api.genetics.AlleleSpeciesRegisterEvent;
import dragonshoard.forestry.api.lepidopterology.IButterflyRoot;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.recipes.RecipeManagers;
import dragonshoard.forestry.arboriculture.IWoodTyped;
import dragonshoard.forestry.arboriculture.ModuleArboriculture;
import dragonshoard.forestry.arboriculture.WoodAccess;
import dragonshoard.forestry.arboriculture.blocks.BlockForestryFenceGate;
import dragonshoard.forestry.arboriculture.blocks.BlockForestryStairs;
import dragonshoard.forestry.arboriculture.items.ItemBlockLeaves;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.fluids.Fluids;
import dragonshoard.forestry.core.models.baker.DoublePassBakedModel;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;
import dragonshoard.forestry.core.utils.RecipeUtil;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.modules.ModuleHelper;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;
import dragonshoard.forestry.registration.LegacyRecipeRegistry;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@ForestryModule(
        moduleID = ExtraTreesModuleUIDs.WOOD,
        containerID = Constants.EXTRA_TREES_MOD_ID,
        name = "Wood",
        unlocalizedDescription = "extratrees.module.wood"
)
public class ModuleWood extends BlankForestryModule {

    public static List<BlockETLog> logs = new ArrayList<>();
    public static List<BlockETLog> logsFireproof = new ArrayList<>();

    public static List<BlockETPlank> planks = new ArrayList<>();
    public static List<BlockETPlank> planksFireproof = new ArrayList<>();

    public static List<BlockETSlab> slabs = new ArrayList<>();
    public static List<BlockETSlab> slabsDouble = new ArrayList<>();
    public static List<BlockETSlab> slabsFireproof = new ArrayList<>();
    public static List<BlockETSlab> slabsDoubleFireproof = new ArrayList<>();

    public static List<BlockForestryStairs<EnumETLog>> stairs =
            new ArrayList<>();
    public static List<BlockForestryStairs<EnumETLog>> stairsFireproof =
            new ArrayList<>();

    public static List<BlockETFence> fences = new ArrayList<>();
    public static List<BlockETFence> fencesFireproof = new ArrayList<>();

    public static List<BlockForestryFenceGate<EnumETLog>> fenceGates =
            new ArrayList<>();
    public static List<BlockForestryFenceGate<EnumETLog>> fenceGatesFireproof =
            new ArrayList<>();

    public static List<BlockETDoor> doors = new ArrayList<>();

    public static List<BlockETDecorativeLeaves> leavesDecorative =
            new ArrayList<>();

    public static Map<String, ItemStack> speciesToLeavesDecorative =
            new HashMap<>();

    public static List<BlockETDefaultLeaves> leavesDefault =
            new ArrayList<>();

    public static List<BlockETDefaultLeavesFruit> leavesDefaultFruit =
            new ArrayList<>();

    @Nullable
    public static BlockMultiFence blockMultiFence;

    @Nullable
    public static BlockShrubLog shrubLog;

    @Nullable
    public static ItemStack getDecorativeLeaves(String speciesUid) {
        ItemStack stack = speciesToLeavesDecorative.get(speciesUid);
        return stack == null ? ItemStack.EMPTY : stack.copy();
    }

    @Override
    public void registerItemsAndBlocks() {
        MinecraftForge.EVENT_BUS.register(this);

        WoodAccess woodAccess = WoodAccess.getInstance();

        registerPlanks();

        /*
         * Logs
         */
        logs = BlockETLog.create(false);
        logsFireproof = BlockETLog.create(true);

        for (BlockETLog block : logs) {
            ExtraTrees.proxy.registerBlock(
                    block,
                    new ItemBlockETWood<>(block)
            );
        }

        for (BlockETLog block : logsFireproof) {
            ExtraTrees.proxy.registerBlock(
                    block,
                    new ItemBlockETWood<>(block)
            );
        }

        registerVariantBlocks(woodAccess, logs, WoodBlockKind.LOG);
        registerVariantBlocks(woodAccess, logsFireproof, WoodBlockKind.LOG);

        /*
         * Planks
         */
        planks = BlockETPlank.create(false);
        planksFireproof = BlockETPlank.create(true);

        for (BlockETPlank block : planks) {
            ExtraTrees.proxy.registerBlock(
                    block,
                    new ItemBlockETWood<>(block)
            );
        }

        for (BlockETPlank block : planksFireproof) {
            ExtraTrees.proxy.registerBlock(
                    block,
                    new ItemBlockETWood<>(block)
            );
        }

        registerVariantBlocks(
                woodAccess,
                planks,
                WoodBlockKind.PLANKS
        );

        registerVariantBlocks(
                woodAccess,
                planksFireproof,
                WoodBlockKind.PLANKS
        );

        /*
         * Slabs
         */
        slabs = BlockETSlab.create(false, false);
        slabsDouble = BlockETSlab.create(false, true);

        for (int i = 0; i < slabs.size(); i++) {
            BlockETSlab slab = slabs.get(i);
            BlockETSlab doubleSlab = slabsDouble.get(i);

            ExtraTrees.proxy.registerBlock(
                    slab,
                    new ItemETSlab(slab, slab, doubleSlab)
            );

            ExtraTrees.proxy.registerBlock(
                    doubleSlab,
                    new ItemETSlab(doubleSlab, slab, doubleSlab)
            );
        }

        slabsFireproof = BlockETSlab.create(true, false);
        slabsDoubleFireproof = BlockETSlab.create(true, true);

        for (int i = 0; i < slabsFireproof.size(); i++) {
            BlockETSlab slab = slabsFireproof.get(i);
            BlockETSlab doubleSlab = slabsDoubleFireproof.get(i);

            ExtraTrees.proxy.registerBlock(
                    slab,
                    new ItemETSlab(slab, slab, doubleSlab)
            );

            ExtraTrees.proxy.registerBlock(
                    doubleSlab,
                    new ItemETSlab(doubleSlab, slab, doubleSlab)
            );
        }

        registerVariantBlocks(
                woodAccess,
                slabs,
                WoodBlockKind.SLAB
        );

        registerVariantBlocks(
                woodAccess,
                slabsFireproof,
                WoodBlockKind.SLAB
        );

        /*
         * Stairs
         */
        stairs = new ArrayList<>();

        for (BlockETPlank plank : planks) {
            for (EnumETLog woodType :
                    plank.getVariant().getAllowedValues()) {

                BlockState modelState =
                        plank.defaultBlockState().setValue(
                                plank.getVariant(),
                                woodType
                        );

                BlockForestryStairs<EnumETLog> stair =
                        new BlockForestryStairs<>(
                                false,
                                modelState,
                                woodType
                        );

                ExtraTrees.proxy.registerBlock(
                        stair,
                        new ItemBlockETWood<>(stair)
                );

                stairs.add(stair);

                registerWithoutVariants(
                        woodAccess,
                        stair,
                        WoodBlockKind.STAIRS
                );
            }
        }

        stairsFireproof = new ArrayList<>();

        for (BlockETPlank plank : planksFireproof) {
            for (EnumETLog woodType :
                    plank.getVariant().getAllowedValues()) {

                BlockState modelState =
                        plank.defaultBlockState().setValue(
                                plank.getVariant(),
                                woodType
                        );

                BlockForestryStairs<EnumETLog> stair =
                        new BlockForestryStairs<>(
                                true,
                                modelState,
                                woodType
                        );

                ExtraTrees.proxy.registerBlock(
                        stair,
                        new ItemBlockETWood<>(stair)
                );

                stairsFireproof.add(stair);

                registerWithoutVariants(
                        woodAccess,
                        stair,
                        WoodBlockKind.STAIRS
                );
            }
        }

        /*
         * Fences
         */
        fences = BlockETFence.create(false);
        fencesFireproof = BlockETFence.create(true);

        for (BlockETFence block : fences) {
            ExtraTrees.proxy.registerBlock(
                    block,
                    new ItemBlockETWood<>(block)
            );

            ModuleArboriculture.validFences.add(block);
        }

        for (BlockETFence block : fencesFireproof) {
            ExtraTrees.proxy.registerBlock(
                    block,
                    new ItemBlockETWood<>(block)
            );

            ModuleArboriculture.validFences.add(block);
        }

        registerVariantBlocks(
                woodAccess,
                fences,
                WoodBlockKind.FENCE
        );

        registerVariantBlocks(
                woodAccess,
                fencesFireproof,
                WoodBlockKind.FENCE
        );

        /*
         * Fence gates
         */
        fenceGates = new ArrayList<>();
        fenceGatesFireproof = new ArrayList<>();

        for (ExtraTreePlanks plankType : ExtraTreePlanks.VALUES) {
            EnumETLog woodType = plankType.getWoodType();

            if (woodType == null) {
                continue;
            }

            BlockForestryFenceGate<EnumETLog> gate =
                    new BlockForestryFenceGate<>(false, woodType);

            ExtraTrees.proxy.registerBlock(
                    gate,
                    new ItemBlockETWood<>(gate)
            );

            fenceGates.add(gate);

            BlockForestryFenceGate<EnumETLog> fireproofGate =
                    new BlockForestryFenceGate<>(true, woodType);

            ExtraTrees.proxy.registerBlock(
                    fireproofGate,
                    new ItemBlockETWood<>(fireproofGate)
            );

            fenceGatesFireproof.add(fireproofGate);

            registerWithoutVariants(
                    woodAccess,
                    gate,
                    WoodBlockKind.FENCE_GATE
            );

            registerWithoutVariants(
                    woodAccess,
                    fireproofGate,
                    WoodBlockKind.FENCE_GATE
            );
        }

        /*
         * Doors
         */
        doors = new ArrayList<>();

        for (EnumETLog woodType : EnumETLog.VALUES) {
            if (!woodType.hasProducts()) {
                continue;
            }

            BlockETDoor door = new BlockETDoor(woodType);

            ExtraTrees.proxy.registerBlock(
                    door,
                    new ItemBlockETWoodDoor(door)
            );

            doors.add(door);

            registerWithoutVariants(
                    woodAccess,
                    door,
                    WoodBlockKind.DOOR
            );
        }

        /*
         * Multi-fence block
         *
         * BlockMultiFence is still using the old 1.12 block, state,
         * and tile-entity APIs. It cannot be registered as a modern
         * BlockItem until that class has been migrated.
         *
         * Keep blockMultiFence nullable for existing integrations.
         */

        /*
         * Default leaves
         */
        leavesDefault = BlockETDefaultLeaves.create();

        for (BlockETDefaultLeaves leaves : leavesDefault) {
            ExtraTrees.proxy.registerBlock(
                    leaves,
                    new ItemBlockLeaves(leaves)
            );

            int firstMetadata = leaves.getBlockNumber() * 4;

            for (int metadata = 0; metadata < 4; metadata++) {
                int absoluteMetadata = firstMetadata + metadata;

                if (absoluteMetadata >= ETTreeDefinition.VALUES.length) {
                    break;
                }

                ETTreeDefinition treeDefinition =
                        leaves.getTreeType(metadata);

                String speciesUid = treeDefinition.getUID();

                BlockState state = leaves.defaultBlockState()
                        .setValue(
                                BlockETDefaultLeaves.VARIANT,
                                treeDefinition
                        );

                BlockRegistration.SPECIES_TO_LEAVES_DEFAULT.put(
                        speciesUid,
                        state
                );
            }
        }

        /*
         * Default leaves with fruit
         */
        leavesDefaultFruit = BlockETDefaultLeavesFruit.create();

        for (BlockETDefaultLeavesFruit leaves : leavesDefaultFruit) {
            ExtraTrees.proxy.registerBlock(
                    leaves,
                    new ItemBlockLeaves(leaves)
            );

            int firstMetadata = leaves.getBlockNumber() * 4;

            for (int metadata = 0; metadata < 4; metadata++) {
                int absoluteMetadata = firstMetadata + metadata;

                if (absoluteMetadata >=
                        dragonshoard.binnie.extratrees.blocks.property
                                .PropertyETTypeFruit.getDefinitions().size()) {
                    break;
                }

                dragonshoard.binnie.extratrees.blocks.property
                        .PropertyETTypeFruit.LeafVariant leafVariant =
                        leaves.getTreeType(metadata);

                String speciesUid = leafVariant.definition.getUID();

                BlockState state = leaves.defaultBlockState()
                        .setValue(
                                BlockETDefaultLeavesFruit.VARIANT,
                                leafVariant
                        );

                BlockRegistration.SPECIES_TO_LEAVES_DEFAULT_FRUIT.put(
                        speciesUid,
                        state
                );
            }
        }

        /*
         * Decorative leaves
         */
        leavesDecorative = BlockETDecorativeLeaves.create();
        speciesToLeavesDecorative = new HashMap<>();

        for (BlockETDecorativeLeaves leaves : leavesDecorative) {
            ExtraTrees.proxy.registerBlock(
                    leaves,
                    new ItemBlockETDecorativeLeaves(leaves)
            );

            for (BlockState state :
                    leaves.getStateDefinition().getPossibleStates()) {

                ETTreeDefinition treeDefinition =
                        state.getValue(leaves.getVariant());

                String speciesUid = treeDefinition.getUID();
                int metadata = leaves.getMetaFromState(state);

                ItemStack stack = new ItemStack(leaves);

                dragonshoard.forestry.core.blocks.TileEntityMetadata
                        .setItemDamage(stack, metadata);

                speciesToLeavesDecorative.put(
                        speciesUid,
                        stack
                );
            }
        }

        /*
         * Shrub log
         */
        shrubLog = new BlockShrubLog();

        ExtraTrees.proxy.registerBlock(
                shrubLog,
                new ItemBlockETWood<>(shrubLog)
        );

        BlockState shrubState = shrubLog.defaultBlockState();

        woodAccess.register(
                EnumShrubLog.INSTANCE,
                WoodBlockKind.LOG,
                false,
                shrubState.setValue(BlockShrubLog.FIREPROOF, false),
                new ItemStack(shrubLog)
        );

        woodAccess.register(
                EnumShrubLog.INSTANCE,
                WoodBlockKind.LOG,
                true,
                shrubState.setValue(BlockShrubLog.FIREPROOF, true),
                new ItemStack(shrubLog)
        );
    }

    /**
     * Registers all wood variants exposed by a block-state property.
     */
    private static void registerVariantBlocks(
            WoodAccess woodAccess,
            List<? extends Block> blocks,
            WoodBlockKind kind
    ) {
        for (Block block : blocks) {
            if (!(block instanceof IWoodTyped woodTyped)) {
                continue;
            }

            boolean registered = false;

            for (Property<?> property :
                    block.getStateDefinition().getProperties()) {

                if (property.getPossibleValues().isEmpty()) {
                    continue;
                }

                Object firstValue =
                        property.getPossibleValues().iterator().next();

                if (!(firstValue instanceof IWoodType)) {
                    continue;
                }

                for (Object value : property.getPossibleValues()) {
                    if (!(value instanceof IWoodType woodType)) {
                        continue;
                    }

                    BlockState state = setProperty(
                            block.defaultBlockState(),
                            property,
                            value
                    );

                    woodAccess.register(
                            woodType,
                            kind,
                            woodTyped.isFireproof(),
                            state,
                            new ItemStack(block)
                    );
                }

                registered = true;
                break;
            }

            if (!registered) {
                registerWithoutVariants(
                        woodAccess,
                        woodTyped,
                        kind
                );
            }
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static BlockState setProperty(
            BlockState state,
            Property property,
            Object value
    ) {
        return state.setValue(property, (Comparable) value);
    }

    private static void registerWithoutVariants(
            WoodAccess woodAccess,
            IWoodTyped woodTyped,
            WoodBlockKind kind
    ) {
        IWoodType woodType = woodTyped.getWoodType(0);

        if (woodType == null) {
            return;
        }

        Block block = (Block) woodTyped;

        woodAccess.register(
                woodType,
                kind,
                woodTyped.isFireproof(),
                block.defaultBlockState(),
                new ItemStack(block)
        );
    }

    public static void registerPlanks() {
        if (CarpentryManager.carpentryInterface == null) {
            return;
        }

        for (VanillaPlanks plank : VanillaPlanks.values()) {
            CarpentryManager.carpentryInterface.registerCarpentryWood(
                    plank.ordinal(),
                    plank
            );
        }

        for (ExtraTreePlanks plank : ExtraTreePlanks.VALUES) {
            CarpentryManager.carpentryInterface.registerCarpentryWood(
                    plank.ordinal() + 32,
                    plank
            );
        }

        for (ForestryPlanks plank : ForestryPlanks.values()) {
            CarpentryManager.carpentryInterface.registerCarpentryWood(
                    plank.ordinal() + 128,
                    plank
            );
        }
    }

    @Override
    public void doInit() {
        AlleleETFruitDefinition.init();
        ETTreeDefinition.initTrees();
        ExtraTreeMutation.init();

        if (ModuleHelper.isEnabled(ForestryModuleUids.LEPIDOPTEROLOGY)) {
            ButterflySpecies.initButterflies();
        }
    }

    @Override
    public void registerRecipes() {
        RecipeUtil recipeUtil =
                new RecipeUtil(Constants.EXTRA_TREES_MOD_ID);

        for (BlockETLog log : logs) {
            LegacyRecipeRegistry.addSmelting(
                    new ItemStack(log),
                    new ItemStack(Items.CHARCOAL),
                    0.15F
            );
        }

        IWoodAccess woodAccess = TreeManager.woodAccess;

        for (EnumETLog log : EnumETLog.VALUES) {
            ItemStack logStack = woodAccess.getStack(
                    log,
                    WoodBlockKind.LOG,
                    false
            );

            ItemStack plankStack = log.getPlank().getStack(false);

            ItemStack fireproofLogStack = woodAccess.getStack(
                    log,
                    WoodBlockKind.LOG,
                    true
            );

            ItemStack fireproofPlankStack =
                    log.getPlank().getStack(true);

            plankStack.setCount(4);

            recipeUtil.addShapelessRecipe(
                    log.getUid() + "_planks",
                    plankStack.copy(),
                    logStack.copy()
            );

            fireproofPlankStack.setCount(4);

            recipeUtil.addShapelessRecipe(
                    log.getUid() + "_fireproof_planks",
                    fireproofPlankStack.copy(),
                    fireproofLogStack.copy()
            );

            if (ModuleHelper.allEnabled(
                    ForestryModuleUids.FACTORY,
                    ForestryModuleUids.APICULTURE
            )) {
                logStack.setCount(1);
                fireproofLogStack.setCount(1);

                RecipeManagers.fabricatorManager.addRecipe(
                        ItemStack.EMPTY,
                        Fluids.GLASS.getFluid(500),
                        fireproofLogStack.copy(),
                        new Object[] {
                                " # ",
                                "#X#",
                                " # ",
                                '#', ItemRegistration.REFRACTORY_WAX.get(),
                                'X', logStack.copy()
                        }
                );
            }
        }

        for (ExtraTreePlanks plankType : ExtraTreePlanks.VALUES) {
            for (boolean fireproof : new boolean[] {false, true}) {
                ItemStack plankStack = woodAccess.getStack(
                        plankType.getWoodType(),
                        WoodBlockKind.PLANKS,
                        fireproof
                );

                ItemStack slabStack = woodAccess.getStack(
                        plankType.getWoodType(),
                        WoodBlockKind.SLAB,
                        fireproof
                );

                ItemStack fenceStack = woodAccess.getStack(
                        plankType.getWoodType(),
                        WoodBlockKind.FENCE,
                        fireproof
                );

                ItemStack gateStack = woodAccess.getStack(
                        plankType.getWoodType(),
                        WoodBlockKind.FENCE_GATE,
                        fireproof
                );

                ItemStack stairStack = woodAccess.getStack(
                        plankType.getWoodType(),
                        WoodBlockKind.STAIRS,
                        fireproof
                );

                String recipeName =
                        plankType.getWoodType().getSerializedName();

                if (fireproof) {
                    recipeName += "_fireproof";
                }

                stairStack.setCount(4);

                recipeUtil.addRecipe(
                        recipeName + "_stairs",
                        stairStack.copy(),
                        "#  ",
                        "## ",
                        "###",
                        '#', plankStack.copy()
                );

                slabStack.setCount(6);

                recipeUtil.addRecipe(
                        recipeName + "_slabs",
                        slabStack.copy(),
                        "###",
                        '#', plankStack.copy()
                );

                fenceStack.setCount(3);
                plankStack.setCount(1);

                recipeUtil.addRecipe(
                        recipeName + "_fences",
                        fenceStack.copy(),
                        "#X#",
                        "#X#",
                        '#', plankStack.copy(),
                        'X', "stickWood"
                );

                gateStack.setCount(1);

                recipeUtil.addRecipe(
                        recipeName + "_fence_gates",
                        gateStack.copy(),
                        "X#X",
                        "X#X",
                        '#', plankStack.copy(),
                        'X', "stickWood"
                );

                if (!fireproof) {
                    ItemStack doorStack = woodAccess.getStack(
                            plankType.getWoodType(),
                            WoodBlockKind.DOOR,
                            false
                    );

                    doorStack.setCount(3);

                    recipeUtil.addRecipe(
                            recipeName + "_doors",
                            doorStack.copy(),
                            "## ",
                            "## ",
                            "## ",
                            '#', plankStack.copy()
                    );
                }
            }

            if (ModuleHelper.allEnabled(
                    ForestryModuleUids.FACTORY,
                    ForestryModuleUids.APICULTURE
            )) {
                ItemStack plankStack = woodAccess.getStack(
                        plankType.getWoodType(),
                        WoodBlockKind.PLANKS,
                        false
                );

                ItemStack fireproofPlankStack = woodAccess.getStack(
                        plankType.getWoodType(),
                        WoodBlockKind.PLANKS,
                        true
                );

                plankStack.setCount(1);
                fireproofPlankStack.setCount(5);

                RecipeManagers.fabricatorManager.addRecipe(
                        ItemStack.EMPTY,
                        Fluids.GLASS.getFluid(500),
                        fireproofPlankStack.copy(),
                        new Object[] {
                                "X#X",
                                "#X#",
                                "X#X",
                                '#', ItemRegistration.REFRACTORY_WAX.get(),
                                'X', plankStack.copy()
                        }
                );
            }
        }

        /*
         * Resin extraction
         */
        addSqueezer(
                EnumVanillaWoodType.SPRUCE,
                ExtraTreeLiquid.Resin,
                50
        );
    }

    private void addSqueezer(
            IWoodType woodType,
            dragonshoard.forestry.core.fluids.ILiquidDefinition liquid,
            int amount,
            float pulpChance
    ) {
        FluidStack liquidStack = liquid.get(amount);

        ItemStack logStack = TreeManager.woodAccess.getStack(
                woodType,
                WoodBlockKind.LOG,
                false
        );

        RecipeManagers.squeezerManager.addRecipe(
                10,
                logStack,
                liquidStack,
                new ItemStack(ItemRegistration.WOOD_PULP.get()),
                (int) (100.0F * pulpChance)
        );
    }

    private void addSqueezer(
            IWoodType woodType,
            dragonshoard.forestry.core.fluids.ILiquidDefinition liquid,
            int amount
    ) {
        addSqueezer(woodType, liquid, amount, 0.5F);
    }

    @SubscribeEvent
    public static void onRegisterAllele(
            AlleleRegisterEvent<IAlleleFruit> event
    ) {
        if (!ForestryAPI.moduleManager.isModuleEnabled(
                Constants.EXTRA_TREES_MOD_ID,
                ExtraTreesModuleUIDs.WOOD
        )) {
            return;
        }

        if (event.getAlleleClass() == IAlleleFruit.class) {
            AlleleETFruitDefinition.preInit();
        }
    }

    @SubscribeEvent
    public static void speciesRegister(
            AlleleSpeciesRegisterEvent<?> event
    ) {
        if (!ForestryAPI.moduleManager.isModuleEnabled(
                Constants.EXTRA_TREES_MOD_ID,
                ExtraTreesModuleUIDs.WOOD
        )) {
            return;
        }

        if (event.getRoot() instanceof ITreeRoot) {
            ETTreeDefinition.preInitTrees();
            ExtraTreePlanks.initWoodTypes();
        } else if (event.getRoot() instanceof IButterflyRoot
                && ModuleHelper.isEnabled(
                        ForestryModuleUids.LEPIDOPTEROLOGY
                )) {
            ButterflySpecies.preInit();
        }
    }

    @Mod.EventBusSubscriber(
            modid = Constants.EXTRA_TREES_MOD_ID,
            bus = Mod.EventBusSubscriber.Bus.MOD,
            value = Dist.CLIENT
    )
    public static class ClientEvents {

        @SubscribeEvent
        public static void onBakeModels(
                ModelEvent.ModifyBakingResult event
        ) {
            Map<String, ETTreeDefinition> treeDefinitions =
                    new HashMap<>();

            for (ETTreeDefinition definition : ETTreeDefinition.values()) {
                treeDefinitions.put(
                        definition.name().toLowerCase(Locale.ROOT),
                        definition
                );
            }

            Map<ResourceLocation, BakedModel> models =
                    event.getModels();

            List<ResourceLocation> modelLocations =
                    new ArrayList<>(models.keySet());

            for (ResourceLocation location : modelLocations) {
                if (!location.getNamespace().equals(
                        Constants.EXTRA_TREES_MOD_ID
                ) || !location.getPath().startsWith("germlings")) {
                    continue;
                }

                if (!(location instanceof ModelResourceLocation modelLocation)) {
                    continue;
                }

                String variant = modelLocation.getVariant();
                int separator = variant.indexOf('=');

                if (separator >= 0) {
                    variant = variant.substring(separator + 1);
                }

                ETTreeDefinition treeSpecies =
                        treeDefinitions.get(
                                variant.toLowerCase(Locale.ROOT)
                        );

                if (treeSpecies == null) {
                    continue;
                }

                BakedModel bakedModel = models.get(location);

                if (bakedModel == null) {
                    continue;
                }

                int primaryColor =
                        treeSpecies.getLeafColor().getRGB();

                int secondaryColor =
                        treeSpecies.getWoodColor().getRGB();

                models.put(
                        location,
                        new DoublePassBakedModel(
                                bakedModel,
                                primaryColor,
                                secondaryColor
                        )
                );
            }
        }
    }
}
