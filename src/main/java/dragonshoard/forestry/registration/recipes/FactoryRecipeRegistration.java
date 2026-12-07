
package dragonshoard.forestry.registration.recipes;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.fluids.FluidStack;

import dragonshoard.forestry.api.circuits.ChipsetManager;
import dragonshoard.forestry.api.circuits.ICircuit;
import dragonshoard.forestry.api.circuits.ICircuitLayout;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.recipes.RecipeManagers;

import dragonshoard.forestry.apiculture.items.EnumPollenCluster;
import dragonshoard.forestry.apiculture.items.EnumPropolis;
import dragonshoard.forestry.apiculture.items.ItemPollenCluster;
import dragonshoard.forestry.apiculture.items.ItemPropolis;

import dragonshoard.forestry.core.ModuleCore;
import dragonshoard.forestry.core.ModuleFluids;
import dragonshoard.forestry.core.blocks.BlockBogEarth;
import dragonshoard.forestry.core.blocks.BlockRegistryCore;
import dragonshoard.forestry.core.circuits.Circuits;
import dragonshoard.forestry.core.circuits.EnumCircuitBoardType;
import dragonshoard.forestry.core.circuits.ItemCircuitBoard;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.fluids.Fluids;
import dragonshoard.forestry.core.items.EnumElectronTube;
import dragonshoard.forestry.core.items.ItemElectronTube;
import dragonshoard.forestry.core.items.ItemRegistryCore;
import dragonshoard.forestry.core.items.ItemRegistryFluids;
import dragonshoard.forestry.core.recipes.RecipeUtil;
import dragonshoard.forestry.core.utils.OreDictUtil;

import dragonshoard.forestry.factory.MachineUIDs;
import dragonshoard.forestry.factory.ModuleFactory;
import dragonshoard.forestry.food.fluids.Juice;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.modules.ModuleHelper;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;

import dragonshoard.forestry.factory.FactoryMachine;
import dragonshoard.binnie.extratrees.items.ExtraTreeItems;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;

public final class FactoryRecipeRegistration {

    private static final int BUCKET_VOLUME = 1000;

    private FactoryRecipeRegistration() {
    }

    public static void register() {
        registerFabricatorRecipes();
        registerSqueezerRecipes();
        registerStillRecipes();
        registerMoistenerRecipes();
        registerFermenterRecipes();
        registerFabricatorSmeltingRecipes();
        registerCarpenterRecipes();
        registerMachineRecipes();
        registerCircuitUpgradeRecipes();
    }

    private static void registerFabricatorRecipes() {
        ItemRegistryCore coreItems = ModuleCore.getItems();
        ItemElectronTube electronTube = coreItems.tubes;

        FluidStack liquidGlass = Fluids.GLASS.getFluid(500);

        if (liquidGlass != null) {
            registerFabricatorTube(
                    electronTube, liquidGlass,
                    EnumElectronTube.COPPER, "ingotCopper"
            );
            registerFabricatorTube(
                    electronTube, liquidGlass,
                    EnumElectronTube.TIN, "ingotTin"
            );
            registerFabricatorTube(
                    electronTube, liquidGlass,
                    EnumElectronTube.BRONZE, "ingotBronze"
            );
            registerFabricatorTube(
                    electronTube, liquidGlass,
                    EnumElectronTube.IRON, "ingotIron"
            );
            registerFabricatorTube(
                    electronTube, liquidGlass,
                    EnumElectronTube.GOLD, "ingotGold"
            );
            registerFabricatorTube(
                    electronTube, liquidGlass,
                    EnumElectronTube.DIAMOND, "gemDiamond"
            );
            registerFabricatorTube(
                    electronTube, liquidGlass,
                    EnumElectronTube.OBSIDIAN, Blocks.OBSIDIAN
            );
            registerFabricatorTube(
                    electronTube, liquidGlass,
                    EnumElectronTube.BLAZE, Items.BLAZE_POWDER
            );
            registerFabricatorTube(
                    electronTube, liquidGlass,
                    EnumElectronTube.EMERALD, "gemEmerald"
            );
            registerFabricatorTube(
                    electronTube, liquidGlass,
                    EnumElectronTube.APATITE, "gemApatite"
            );
            registerFabricatorTube(
                    electronTube, liquidGlass,
                    EnumElectronTube.LAPIS, Items.LAPIS_LAZULI
            );

            RecipeManagers.fabricatorManager.addRecipe(
                    ItemStack.EMPTY,
                    liquidGlass,
                    electronTube.get(EnumElectronTube.ENDER, 4),
                    new Object[] {
                            " X ",
                            "#X#",
                            "XXX",
                            '#', Items.ENDER_EYE,
                            'X', Blocks.END_STONE
                    }
            );

            RecipeManagers.fabricatorManager.addRecipe(
                    ItemStack.EMPTY,
                    liquidGlass,
                    electronTube.get(EnumElectronTube.ORCHID, 4),
                    new Object[] {
                            " X ",
                            "#X#",
                            "XXX",
                            '#', Items.REPEATER,
                            'X', Blocks.REDSTONE_ORE
                    }
            );

            RecipeManagers.fabricatorManager.addRecipe(
                    ItemStack.EMPTY,
                    liquidGlass,
                    coreItems.flexibleCasing.getItemStack(),
                    new Object[] {
                            "#E#",
                            "B B",
                            "#E#",
                            '#', OreDictUtil.INGOT_BRONZE,
                            'B', OreDictUtil.SLIMEBALL,
                            'E', "gemEmerald"
                    }
            );
        }

        registerFabricatorGlassRecipes();
    }

    private static void registerFabricatorTube(
            ItemElectronTube electronTube,
            FluidStack liquidGlass,
            EnumElectronTube tube,
            Object ingredient) {

        RecipeManagers.fabricatorManager.addRecipe(
                ItemStack.EMPTY,
                liquidGlass,
                electronTube.get(tube, 4),
                new Object[] {
                        " X ",
                        "#X#",
                        "XXX",
                        '#', OreDictUtil.DUST_REDSTONE,
                        'X', ingredient
                }
        );
    }

    private static void registerFabricatorGlassRecipes() {
        String[] dyes = {
                "dyeBlack",
                "dyeRed",
                "dyeGreen",
                "dyeBrown",
                "dyeBlue",
                "dyePurple",
                "dyeCyan",
                "dyeLightGray",
                "dyeGray",
                "dyePink",
                "dyeLime",
                "dyeYellow",
                "dyeLightBlue",
                "dyeMagenta",
                "dyeOrange",
                "dyeWhite"
        };

        // Legacy stained-glass metadata order, indexed from 0 to 15.
        net.minecraft.world.level.block.Block[] stainedGlass = {
                Blocks.WHITE_STAINED_GLASS,
                Blocks.ORANGE_STAINED_GLASS,
                Blocks.MAGENTA_STAINED_GLASS,
                Blocks.LIGHT_BLUE_STAINED_GLASS,
                Blocks.YELLOW_STAINED_GLASS,
                Blocks.LIME_STAINED_GLASS,
                Blocks.PINK_STAINED_GLASS,
                Blocks.GRAY_STAINED_GLASS,
                Blocks.LIGHT_GRAY_STAINED_GLASS,
                Blocks.CYAN_STAINED_GLASS,
                Blocks.PURPLE_STAINED_GLASS,
                Blocks.BLUE_STAINED_GLASS,
                Blocks.BROWN_STAINED_GLASS,
                Blocks.GREEN_STAINED_GLASS,
                Blocks.RED_STAINED_GLASS,
                Blocks.BLACK_STAINED_GLASS
        };

        FluidStack liquidGlassBucket =
                Fluids.GLASS.getFluid(BUCKET_VOLUME);

        FluidStack liquidGlassX4 =
                Fluids.GLASS.getFluid(BUCKET_VOLUME * 4);

        if (!ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)) {
            return;
        }

        if (liquidGlassBucket == null || liquidGlassX4 == null) {
            return;
        }

        ItemStack waxCast =
                new ItemStack(ItemRegistration.WAX_CAST.get());

        for (int i = 0; i < 16; i++) {
            RecipeManagers.fabricatorManager.addRecipe(
                    waxCast,
                    liquidGlassBucket,
                    new ItemStack(stainedGlass[15 - i], 4),
                    new Object[] {
                            "#",
                            "X",
                            '#', dyes[i],
                            'X', new ItemStack(ItemRegistration.PROPOLIS.get())
                    }
            );
        }

        RecipeManagers.fabricatorManager.addRecipe(
                waxCast,
                liquidGlassX4,
                new ItemStack(Blocks.GLASS),
                new Object[] {
                        "X",
                        'X', ItemRegistration.PROPOLIS.get()
                }
        );

        /*
         * The old wildcard propolis ingredient matched every overlay.
         * The modern overlay items store their variant in NBT, so register
         * one recipe for each propolis variant instead.
         */
        ItemPropolis propolis =
                (ItemPropolis) ItemRegistration.PROPOLIS.get();

        for (EnumPropolis variant : EnumPropolis.VALUES) {
            ItemStack propolisStack = propolis.get(variant, 1);

            for (int i = 0; i < 16; i++) {
                RecipeManagers.fabricatorManager.addRecipe(
                        waxCast,
                        liquidGlassBucket,
                        new ItemStack(stainedGlass[15 - i], 4),
                        new Object[] {
                                "#",
                                "X",
                                '#', dyes[i],
                                'X', propolisStack
                        }
                );
            }

            RecipeManagers.fabricatorManager.addRecipe(
                    waxCast,
                    liquidGlassX4,
                    new ItemStack(Blocks.GLASS),
                    new Object[] {
                            "X",
                            'X', propolisStack
                    }
            );
        }
    }

    private static void registerSqueezerRecipes() {
        ItemRegistryCore coreItems = ModuleCore.getItems();

        int appleJuiceAmount =
                ForestryAPI.activeMode.getIntegerSetting(
                        "squeezer.liquid.apple"
                );

        /*
         * Vanilla fruit and vegetable juices use the Extra Trees Fruit Press.
         */
        if (RecipeManagers.fruitPressManager != null) {
        	RecipeManagers.fruitPressManager.addRecipe(
                    new ItemStack(Items.APPLE),
                    Juice.Apple.get(appleJuiceAmount)
            );

        	RecipeManagers.fruitPressManager.addRecipe(
                    new ItemStack(Items.CARROT),
                    Juice.Carrot.get(appleJuiceAmount)
            );
        }
        
        int seedOilAmount =
                ForestryAPI.activeMode.getIntegerSetting(
                        "squeezer.liquid.seed"
                );

        FluidStack seedOil =
                Fluids.SEED_OIL.getFluid(seedOilAmount);

        if (seedOil != null) {
            RecipeManagers.squeezerManager.addRecipe(
                    10, new ItemStack(Items.WHEAT_SEEDS), seedOil
            );
            RecipeManagers.squeezerManager.addRecipe(
                    10, new ItemStack(Items.PUMPKIN_SEEDS), seedOil
            );
            RecipeManagers.squeezerManager.addRecipe(
                    10, new ItemStack(Items.MELON_SEEDS), seedOil
            );
            RecipeManagers.squeezerManager.addRecipe(
                    10, new ItemStack(Items.BEETROOT_SEEDS), seedOil
            );
        }

        RecipeManagers.squeezerManager.addRecipe(
                10,
                new ItemStack(Blocks.CACTUS),
                new FluidStack(
                        net.minecraft.world.level.material.Fluids.WATER,
                        500
                )
        );

        NonNullList<ItemStack> lavaResources = NonNullList.create();
        lavaResources.add(coreItems.phosphor.getItemStack(2));
        lavaResources.add(new ItemStack(Blocks.COBBLESTONE));

        RecipeManagers.squeezerManager.addRecipe(
                10,
                lavaResources,
                new FluidStack(
                        net.minecraft.world.level.material.Fluids.LAVA,
                        1600
                )
        );

        NonNullList<ItemStack> iceResources = NonNullList.create();
        iceResources.add(new ItemStack(Items.SNOWBALL));
        iceResources.add(coreItems.craftingMaterial.getIceShard(4));

        FluidStack liquidIce = Fluids.ICE.getFluid(4000);

        if (liquidIce != null) {
            RecipeManagers.squeezerManager.addRecipe(
                    10, iceResources, liquidIce
            );
        }
    }

    private static void registerStillRecipes() {
        FluidStack biomass =
                Fluids.BIOMASS.getFluid(
                        Constants.STILL_DESTILLATION_INPUT
                );

        FluidStack ethanol =
                Fluids.BIO_ETHANOL.getFluid(
                        Constants.STILL_DESTILLATION_OUTPUT
                );

        if (biomass != null && ethanol != null) {
            RecipeManagers.stillManager.addRecipe(
                    Constants.STILL_DESTILLATION_DURATION,
                    biomass,
                    ethanol
            );
        }
    }

    private static void registerMoistenerRecipes() {
        RecipeManagers.moistenerManager.addRecipe(
                new ItemStack(Items.WHEAT_SEEDS),
                new ItemStack(Blocks.MYCELIUM),
                5000
        );

        RecipeManagers.moistenerManager.addRecipe(
                new ItemStack(Blocks.COBBLESTONE),
                new ItemStack(Blocks.MOSSY_COBBLESTONE),
                20000
        );

        RecipeManagers.moistenerManager.addRecipe(
                new ItemStack(Blocks.STONE_BRICKS),
                new ItemStack(Blocks.MOSSY_STONE_BRICKS),
                20000
        );

        RecipeManagers.moistenerManager.addRecipe(
                new ItemStack(Blocks.SPRUCE_LEAVES),
                new ItemStack(Blocks.PODZOL),
                5000
        );
    }

    private static void registerFermenterRecipes() {
        int saplingYield =
                ForestryAPI.activeMode.getIntegerSetting(
                        "fermenter.yield.sapling"
                );

        int cactusYield =
                ForestryAPI.activeMode.getIntegerSetting(
                        "fermenter.yield.cactus"
                );

        int wheatYield =
                ForestryAPI.activeMode.getIntegerSetting(
                        "fermenter.yield.wheat"
                );

        int caneYield =
                ForestryAPI.activeMode.getIntegerSetting(
                        "fermenter.yield.cane"
                );

        int mushroomYield =
                ForestryAPI.activeMode.getIntegerSetting(
                        "fermenter.yield.mushroom"
                );

        addFermenterRecipe(OreDictUtil.TREE_SAPLING, saplingYield);
        addFermenterRecipe(OreDictUtil.BLOCK_CACTUS, cactusYield);
        addFermenterRecipe(OreDictUtil.CROP_WHEAT, wheatYield);
        addFermenterRecipe(OreDictUtil.CROP_POTATO, wheatYield * 2);
        addFermenterRecipe(OreDictUtil.SUGARCANE, caneYield);

        addFermenterRecipe(
                new ItemStack(Blocks.BROWN_MUSHROOM),
                mushroomYield
        );

        addFermenterRecipe(
                new ItemStack(Blocks.RED_MUSHROOM),
                mushroomYield
        );
    }

    private static void addFermenterRecipe(
            String resource,
            int fermentationValue) {

        FluidStack biomass = Fluids.BIOMASS.getFluid(1);

        if (biomass != null) {
            RecipeManagers.fermenterManager.addRecipe(
                    resource,
                    fermentationValue,
                    1.0F,
                    biomass
            );
        }
    }

    private static void addFermenterRecipe(
            ItemStack resource,
            int fermentationValue) {

        FluidStack biomass = Fluids.BIOMASS.getFluid(1);

        if (biomass != null) {
            RecipeManagers.fermenterManager.addRecipe(
                    resource,
                    fermentationValue,
                    1.0F,
                    biomass
            );
        }
    }

    private static void registerFabricatorSmeltingRecipes() {
        FluidStack liquidGlass375 = Fluids.GLASS.getFluid(375);
        FluidStack liquidGlassBucket =
                Fluids.GLASS.getFluid(BUCKET_VOLUME);
        FluidStack liquidGlassX4 =
                Fluids.GLASS.getFluid(BUCKET_VOLUME * 4);

        if (liquidGlass375 == null
                || liquidGlassBucket == null
                || liquidGlassX4 == null) {
            return;
        }

        RecipeManagers.fabricatorSmeltingManager.addSmelting(
                new ItemStack(Blocks.GLASS),
                liquidGlassBucket,
                1000
        );

        RecipeManagers.fabricatorSmeltingManager.addSmelting(
                new ItemStack(Blocks.GLASS_PANE),
                liquidGlass375,
                1000
        );

        RecipeManagers.fabricatorSmeltingManager.addSmelting(
                new ItemStack(Blocks.SAND),
                liquidGlassBucket,
                3000
        );

        RecipeManagers.fabricatorSmeltingManager.addSmelting(
                new ItemStack(Blocks.RED_SAND),
                liquidGlassBucket,
                3000
        );

        RecipeManagers.fabricatorSmeltingManager.addSmelting(
                new ItemStack(Blocks.SANDSTONE),
                liquidGlassX4,
                4800
        );

        RecipeManagers.fabricatorSmeltingManager.addSmelting(
                new ItemStack(Blocks.CHISELED_SANDSTONE),
                liquidGlassX4,
                4800
        );

        RecipeManagers.fabricatorSmeltingManager.addSmelting(
                new ItemStack(Blocks.SMOOTH_SANDSTONE),
                liquidGlassX4,
                4800
        );
    }

    private static void registerCarpenterRecipes() {
        ItemRegistryCore coreItems = ModuleCore.getItems();
        BlockRegistryCore coreBlocks = ModuleCore.getBlocks();
        ItemRegistryFluids fluidItems = ModuleFluids.getItems();

        RecipeManagers.carpenterManager.addRecipe(
                50,
                Fluids.SEED_OIL.getFluid(250),
                ItemStack.EMPTY,
                coreItems.impregnatedCasing.getItemStack(),
                "###",
                "# #",
                "###",
                '#', OreDictUtil.LOG_WOOD
        );
/*
        RecipeManagers.carpenterManager.addRecipe(
                50,
                Fluids.SEED_OIL.getFluid(500),
                ItemStack.EMPTY,
                new ItemStack(coreBlocks.escritoire),
                "#  ",
                "###",
                "# #",
                '#', OreDictUtil.PLANK_WOOD
        );
*/
        RecipeManagers.carpenterManager.addRecipe(
                10,
                Fluids.SEED_OIL.getFluid(100),
                ItemStack.EMPTY,
                coreItems.stickImpregnated.getItemStack(2),
                "#",
                "#",
                '#', OreDictUtil.LOG_WOOD
        );

        RecipeManagers.carpenterManager.addRecipe(
                5,
                new FluidStack(
                        net.minecraft.world.level.material.Fluids.WATER,
                        250
                ),
                ItemStack.EMPTY,
                coreItems.woodPulp.getItemStack(4),
                "#",
                '#', OreDictUtil.LOG_WOOD
        );

        RecipeManagers.carpenterManager.addRecipe(
                5,
                new FluidStack(
                        net.minecraft.world.level.material.Fluids.WATER,
                        250
                ),
                ItemStack.EMPTY,
                new ItemStack(Items.PAPER),
                "#",
                "#",
                '#', OreDictUtil.PULP_WOOD
        );

        RecipeManagers.carpenterManager.addRecipe(
                5,
                new FluidStack(
                        net.minecraft.world.level.material.Fluids.WATER,
                        1000
                ),
                ItemStack.EMPTY,
                new ItemStack(coreBlocks.humus, 9),
                "###",
                "#X#",
                "###",
                '#', Blocks.DIRT,
                'X', coreItems.mulch
        );

        RecipeManagers.carpenterManager.addRecipe(
                5,
                new FluidStack(
                        net.minecraft.world.level.material.Fluids.WATER,
                        1000
                ),
                ItemStack.EMPTY,
                coreBlocks.bogEarth.get(
                        BlockBogEarth.SoilType.BOG_EARTH,
                        8
                ),
                "#X#",
                "XYX",
                "#X#",
                '#', Blocks.DIRT,
                'X', OreDictUtil.SAND,
                'Y', coreItems.mulch
        );

        RecipeManagers.carpenterManager.addRecipe(
                75,
                new FluidStack(
                        net.minecraft.world.level.material.Fluids.WATER,
                        5000
                ),
                ItemStack.EMPTY,
                coreItems.hardenedCasing.getItemStack(),
                "# #",
                " Y ",
                "# #",
                '#', OreDictUtil.GEM_DIAMOND,
                'Y', coreItems.sturdyCasing
        );

        registerCircuitBoardRecipes(coreItems);

        registerRainSubstrateRecipes(coreItems, fluidItems);

        registerCarpenterUtilityRecipes(coreItems);
    }

    private static void registerCircuitBoardRecipes(
            ItemRegistryCore coreItems) {

        ItemStack basicCircuitboard =
                ItemCircuitBoard.createCircuitboard(
                        EnumCircuitBoardType.BASIC,
                        null,
                        new ICircuit[] {}
                );

        ItemStack enhancedCircuitboard =
                ItemCircuitBoard.createCircuitboard(
                        EnumCircuitBoardType.ENHANCED,
                        null,
                        new ICircuit[] {}
                );

        ItemStack refinedCircuitboard =
                ItemCircuitBoard.createCircuitboard(
                        EnumCircuitBoardType.REFINED,
                        null,
                        new ICircuit[] {}
                );

        ItemStack intricateCircuitboard =
                ItemCircuitBoard.createCircuitboard(
                        EnumCircuitBoardType.INTRICATE,
                        null,
                        new ICircuit[] {}
                );

        RecipeManagers.carpenterManager.addRecipe(
                20,
                water(1000),
                ItemStack.EMPTY,
                basicCircuitboard,
                "R R",
                "R#R",
                "R R",
                '#', OreDictUtil.INGOT_TIN,
                'R', OreDictUtil.DUST_REDSTONE
        );

        RecipeManagers.carpenterManager.addRecipe(
                40,
                water(1000),
                ItemStack.EMPTY,
                enhancedCircuitboard,
                "R#R",
                "R#R",
                "R#R",
                '#', OreDictUtil.INGOT_BRONZE,
                'R', OreDictUtil.DUST_REDSTONE
        );

        RecipeManagers.carpenterManager.addRecipe(
                80,
                water(1000),
                ItemStack.EMPTY,
                refinedCircuitboard,
                "R#R",
                "R#R",
                "R#R",
                '#', OreDictUtil.INGOT_IRON,
                'R', OreDictUtil.DUST_REDSTONE
        );

        RecipeManagers.carpenterManager.addRecipe(
                80,
                water(1000),
                ItemStack.EMPTY,
                intricateCircuitboard,
                "R#R",
                "R#R",
                "R#R",
                '#', OreDictUtil.INGOT_GOLD,
                'R', OreDictUtil.DUST_REDSTONE
        );

        RecipeManagers.carpenterManager.addRecipe(
                40,
                water(1000),
                ItemStack.EMPTY,
                coreItems.solderingIron.getItemStack(),
                " # ",
                "# #",
                "  B",
                '#', OreDictUtil.INGOT_IRON,
                'B', OreDictUtil.INGOT_BRONZE
        );
    }

    private static void registerRainSubstrateRecipes(
            ItemRegistryCore coreItems,
            ItemRegistryFluids fluidItems) {

        if (!ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)) {
            return;
        }

        ItemPollenCluster pollen =
                ItemRegistration.POLLEN.get();

        ItemStack honeyDrop =
                new ItemStack(ItemRegistration.HONEY_DROP.get());

        ItemStack honeydew =
                new ItemStack(ItemRegistration.HONEYDEW.get());

        ItemStack royalJelly =
                new ItemStack(ItemRegistration.ROYAL_JELLY.get());

        for (EnumPollenCluster variant : EnumPollenCluster.VALUES) {
            ItemStack pollenStack = pollen.get(variant, 1);

            RecipeManagers.carpenterManager.addRecipe(
                    5,
                    water(1000),
                    ItemStack.EMPTY,
                    coreItems.iodineCharge.getItemStack(),
                    "Z#Z",
                    "#Y#",
                    "X#X",
                    '#', pollenStack,
                    'X', Items.GUNPOWDER,
                    'Y', fluidItems.canEmpty,
                    'Z', honeyDrop
            );
        }

        RecipeManagers.carpenterManager.addRecipe(
                5,
                water(1000),
                ItemStack.EMPTY,
                coreItems.craftingMaterial.getDissipationCharge(),
                "Z#Z",
                "#Y#",
                "X#X",
                '#', royalJelly,
                'X', Items.GUNPOWDER,
                'Y', fluidItems.canEmpty,
                'Z', honeydew
        );
    }

    private static void registerCarpenterUtilityRecipes(
            ItemRegistryCore coreItems) {

        RecipeManagers.carpenterManager.addRecipe(
                100,
                ItemStack.EMPTY,
                new ItemStack(Items.ENDER_PEARL),
                " # ",
                "###",
                " # ",
                '#', coreItems.craftingMaterial.getPulsatingMesh()
        );

        RecipeManagers.carpenterManager.addRecipe(
                10,
                water(500),
                ItemStack.EMPTY,
                coreItems.craftingMaterial.getWovenSilk(),
                "###",
                "###",
                "###",
                '#', coreItems.craftingMaterial.getSilkWisp()
        );

        RecipeManagers.carpenterManager.addRecipe(
                5,
                water(1000),
                ItemStack.EMPTY,
                coreItems.carton.getItemStack(2),
                " # ",
                "# #",
                " # ",
                '#', OreDictUtil.PULP_WOOD
        );

        RecipeManagers.carpenterManager.addRecipe(
                20,
                null,
                coreItems.carton.getItemStack(),
                coreItems.kitPickaxe.getItemStack(),
                new Object[] {
                        "###",
                        " X ",
                        " X ",
                        '#', OreDictUtil.INGOT_BRONZE,
                        'X', OreDictUtil.STICK_WOOD
                }
        );

        RecipeManagers.carpenterManager.addRecipe(
                20,
                null,
                coreItems.carton.getItemStack(),
                coreItems.kitShovel.getItemStack(),
                new Object[] {
                        " # ",
                        " X ",
                        " X ",
                        '#', OreDictUtil.INGOT_BRONZE,
                        'X', OreDictUtil.STICK_WOOD
                }
        );

        ItemStack ingotBronze = coreItems.ingotBronze.copy();
        ingotBronze.setCount(2);

        RecipeManagers.carpenterManager.addRecipe(
                ItemStack.EMPTY,
                ingotBronze,
                "#",
                '#', coreItems.brokenBronzePickaxe
        );

        ingotBronze = coreItems.ingotBronze.copy();
        ingotBronze.setCount(1);

        RecipeManagers.carpenterManager.addRecipe(
                ItemStack.EMPTY,
                ingotBronze,
                "#",
                '#', coreItems.brokenBronzeShovel
        );

        
    }

    private static void registerMachineRecipes() {
        ItemRegistryCore coreItems = ModuleCore.getItems();
        ItemRegistryFluids fluidItems = ModuleFluids.getItems();

        if (ModuleFactory.machineEnabled(MachineUIDs.BOTTLER)) {
            RecipeUtil.addRecipe(
                    MachineUIDs.BOTTLER,
                    BlockRegistration.BOTTLER.get(),
                    "X#X",
                    "#Y#",
                    "X#X",
                    '#', OreDictUtil.BLOCK_GLASS,
                    'X', fluidItems.canEmpty,
                    'Y', coreItems.sturdyCasing
            );
        }

        if (ModuleFactory.machineEnabled(MachineUIDs.CARPENTER)) {
            RecipeUtil.addRecipe(
                    MachineUIDs.CARPENTER,
                    BlockRegistration.CARPENTER.get(),
                    "X#X",
                    "XYX",
                    "X#X",
                    '#', OreDictUtil.BLOCK_GLASS,
                    'X', OreDictUtil.INGOT_BRONZE,
                    'Y', coreItems.sturdyCasing
            );
        }

        if (ModuleFactory.machineEnabled(MachineUIDs.CENTRIFUGE)) {
            RecipeUtil.addRecipe(
                    MachineUIDs.CENTRIFUGE,
                    BlockRegistration.CENTRIFUGE.get(),
                    "X#X",
                    "XYX",
                    "X#X",
                    '#', OreDictUtil.BLOCK_GLASS,
                    'X', OreDictUtil.INGOT_COPPER,
                    'Y', coreItems.sturdyCasing
            );
        }

        if (ModuleFactory.machineEnabled(MachineUIDs.FERMENTER)) {
            RecipeUtil.addRecipe(
                    MachineUIDs.FERMENTER,
                    BlockRegistration.FERMENTER.get(),
                    "X#X",
                    "#Y#",
                    "X#X",
                    '#', OreDictUtil.BLOCK_GLASS,
                    'X', OreDictUtil.GEAR_BRONZE,
                    'Y', coreItems.sturdyCasing
            );
        }

        if (ModuleFactory.machineEnabled(MachineUIDs.MOISTENER)) {
            RecipeUtil.addRecipe(
                    MachineUIDs.MOISTENER,
                    BlockRegistration.MOISTENER.get(),
                    "X#X",
                    "#Y#",
                    "X#X",
                    '#', OreDictUtil.BLOCK_GLASS,
                    'X', OreDictUtil.GEAR_COPPER,
                    'Y', coreItems.sturdyCasing
            );
        }

        if (ModuleFactory.machineEnabled(MachineUIDs.SQUEEZER)) {
            RecipeUtil.addRecipe(
                    MachineUIDs.SQUEEZER,
                    BlockRegistration.SQUEEZER.get(),
                    "X#X",
                    "XYX",
                    "X#X",
                    '#', OreDictUtil.BLOCK_GLASS,
                    'X', OreDictUtil.INGOT_TIN,
                    'Y', coreItems.sturdyCasing
            );
        }

        if (ModuleFactory.machineEnabled(MachineUIDs.STILL)) {
            RecipeUtil.addRecipe(
                    MachineUIDs.STILL,
                    BlockRegistration.STILL.get(),
                    "X#X",
                    "#Y#",
                    "X#X",
                    '#', OreDictUtil.BLOCK_GLASS,
                    'X', OreDictUtil.DUST_REDSTONE,
                    'Y', coreItems.sturdyCasing
            );
        }

        if (ModuleFactory.machineEnabled(MachineUIDs.RAINMAKER)) {
            RecipeUtil.addRecipe(
                    MachineUIDs.RAINMAKER,
                    BlockRegistration.RAINMAKER.get(),
                    "X#X",
                    "#Y#",
                    "X#X",
                    '#', OreDictUtil.BLOCK_GLASS,
                    'X', OreDictUtil.GEAR_TIN,
                    'Y', coreItems.hardenedCasing
            );
        }

        if (ModuleFactory.machineEnabled(MachineUIDs.FABRICATOR)) {
            RecipeUtil.addRecipe(
                    MachineUIDs.FABRICATOR,
                    BlockRegistration.FABRICATOR.get(),
                    "X#X",
                    "#Y#",
                    "XZX",
                    '#', OreDictUtil.BLOCK_GLASS,
                    'X', OreDictUtil.INGOT_GOLD,
                    'Y', coreItems.sturdyCasing,
                    'Z', OreDictUtil.CHEST_WOOD
            );
        }

        if (ModuleFactory.machineEnabled(MachineUIDs.RAINTANK)) {
            RecipeUtil.addRecipe(
                    MachineUIDs.RAINTANK,
                    BlockRegistration.RAINTANK.get(),
                    "X#X",
                    "XYX",
                    "X#X",
                    '#', OreDictUtil.BLOCK_GLASS,
                    'X', OreDictUtil.INGOT_IRON,
                    'Y', coreItems.sturdyCasing
            );
        }

        // Migrated Extra Trees machines

        RecipeUtil.addRecipe(
                MachineUIDs.LUMBERMILL,
                FactoryMachine.LUMBERMILL.get(1),
                "gAg",
                "GsG",
                "gPg",
                'G', Blocks.GLASS,
                'g', ExtraTreeItems.PROVEN_GEAR.get(1),
                'A', Items.IRON_AXE,
                's', ItemRegistration.STURDY_CASING.get(),
                'P', OreDictUtil.GEAR_BRONZE
        );

        RecipeUtil.addRecipe(
                MachineUIDs.FRUIT_PRESS,
                FactoryMachine.FRUIT_PRESS.get(1),
                "iGi",
                "tSt",
                "tPt",
                'i', OreDictUtil.INGOT_IRON,
                'G', Blocks.GLASS,
                't', OreDictUtil.INGOT_TIN,
                'S', ItemRegistration.STURDY_CASING.get(),
                'P', OreDictUtil.GEAR_BRONZE
        );

        RecipeUtil.addRecipe(
                MachineUIDs.BREWERY,
                FactoryMachine.BREWERY.get(1),
                "bGb",
                "iSi",
                "bPb",
                'i', OreDictUtil.INGOT_IRON,
                'G', Blocks.GLASS,
                'b', OreDictUtil.GEAR_BRONZE,
                'S', ItemRegistration.STURDY_CASING.get(),
                'P', OreDictUtil.GEAR_BRONZE
        );

        RecipeUtil.addRecipe(
                MachineUIDs.DISTILLERY,
                FactoryMachine.DISTILLERY.get(1),
                "rGr",
                "iSi",
                "rPr",
                'i', OreDictUtil.INGOT_IRON,
                'G', Blocks.GLASS,
                'r', OreDictUtil.DUST_REDSTONE,
                'S', ItemRegistration.STURDY_CASING.get(),
                'P', OreDictUtil.GEAR_BRONZE
        );

        // Designer machines require the Extra Trees Carpentry module.
        if (ForestryAPI.moduleManager.isModuleEnabled(
                Constants.EXTRA_TREES_MOD_ID,
                ExtraTreesModuleUIDs.CARPENTRY
        )) {
            RecipeUtil.addRecipe(
                    MachineUIDs.WOODWORKER,
                    FactoryMachine.WOODWORKER.get(1),
                    "wGw",
                    "GsG",
                    "ggg",
                    'G', Blocks.GLASS,
                    'g', ExtraTreeItems.PROVEN_GEAR.get(1),
                    'w', OreDictUtil.PLANK_WOOD,
                    's', ItemRegistration.IMPREGNATED_CASING.get()
            );

            RecipeUtil.addRecipe(
                    MachineUIDs.PANELWORKER,
                    FactoryMachine.PANELWORKER.get(1),
                    "wGw",
                    "GsG",
                    "ggg",
                    'G', Blocks.GLASS,
                    'g', ExtraTreeItems.PROVEN_GEAR.get(1),
                    'w', OreDictUtil.SLAB_WOOD,
                    's', ItemRegistration.IMPREGNATED_CASING.get()
            );

            RecipeUtil.addRecipe(
                    MachineUIDs.GLASSWORKER,
                    FactoryMachine.GLASSWORKER.get(1),
                    "wGw",
                    "GsG",
                    "ggg",
                    'G', Blocks.GLASS,
                    'g', ExtraTreeItems.PROVEN_GEAR.get(1),
                    'w', Blocks.GLASS,
                    's', ItemRegistration.IMPREGNATED_CASING.get()
            );
        }

    }

    private static void registerCircuitUpgradeRecipes() {
        ICircuitLayout layout =
                ChipsetManager.circuitRegistry.getLayout(
                        "dragonshoard.forestry.machine.upgrade"
                );

        if (layout == null) {
            return;
        }

        ItemRegistryCore coreItems = ModuleCore.getItems();

        ChipsetManager.solderManager.addRecipe(
                layout,
                coreItems.tubes.get(EnumElectronTube.EMERALD, 1),
                Circuits.machineSpeedUpgrade1
        );

        ChipsetManager.solderManager.addRecipe(
                layout,
                coreItems.tubes.get(EnumElectronTube.BLAZE, 1),
                Circuits.machineSpeedUpgrade2
        );

        ChipsetManager.solderManager.addRecipe(
                layout,
                coreItems.tubes.get(EnumElectronTube.GOLD, 1),
                Circuits.machineEfficiencyUpgrade1
        );
    }

    private static FluidStack water(int amount) {
        return new FluidStack(
                net.minecraft.world.level.material.Fluids.WATER,
                amount
        );
    }
}
