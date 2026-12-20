
package dragonshoard.arboretum.genetics.modules;

import net.minecraftforge.fluids.FluidStack;
import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.api.recipes.RecipeManagers;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.items.EnumContainerType;
import dragonshoard.arboretum.core.items.ItemMisc;
import dragonshoard.arboretum.core.recipes.RecipeUtil;
import dragonshoard.arboretum.genetics.Genetics;
import dragonshoard.arboretum.genetics.item.GeneticsItems;
import dragonshoard.arboretum.genetics.item.ItemAnalyst;
import dragonshoard.arboretum.genetics.item.ItemDatabase;
import dragonshoard.arboretum.genetics.item.ItemMasterRegistry;
import dragonshoard.arboretum.genetics.item.ItemPunnettSquare;
import dragonshoard.arboretum.genetics.item.ItemRegistry;
import dragonshoard.arboretum.genetics.item.ItemSequence;
import dragonshoard.arboretum.genetics.item.ItemSerum;
import dragonshoard.arboretum.genetics.item.ItemSerumArray;
import dragonshoard.arboretum.genetics.recipes.RegistryRecipe;
import dragonshoard.arboretum.modules.BlankForestryModule;
import dragonshoard.arboretum.registration.ItemRegistration;
import dragonshoard.arboretum.registration.LegacyRecipeRegistry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

@ForestryModule(
        moduleID = GeneticsModuleUIDs.CORE,
        containerID = Constants.GENETICS_MOD_ID,
        name = "Core",
        unlocalizedDescription = "genetics.module.core",
        coreModule = true
)
public class ModuleCore extends BlankForestryModule {

    public static ItemSerum itemSerum;
    public static ItemSequence itemSequencer;
    public static ItemDatabase database;
    public static ItemAnalyst analyst;
    public static Item registry;
    public static Item masterRegistry;
    public static ItemSerumArray itemSerumArray;
    public static Item itemGenetics;
    public static ItemPunnettSquare itemPunnettSquare;


    @Override
    public void registerItemsAndBlocks() {
        itemSerum = new ItemSerum();
        ItemRegistration.register("serum", () -> itemSerum);
        Genetics.proxy.registerItem(itemSerum);

        itemSerumArray = new ItemSerumArray();
        ItemRegistration.register("serum_array", () -> itemSerumArray);
        Genetics.proxy.registerItem(itemSerumArray);

        database = new ItemDatabase();
        ItemRegistration.register("genetics_database", () -> database);
        Genetics.proxy.registerItem(database);

        analyst = new ItemAnalyst();
        ItemRegistration.register("analyst", () -> analyst);
        Genetics.proxy.registerItem(analyst);

        registry = new ItemRegistry();
        ItemRegistration.register("registry", () -> registry);
        Genetics.proxy.registerItem(registry);

        masterRegistry = new ItemMasterRegistry();
        ItemRegistration.register("master_registry", () -> masterRegistry);
        Genetics.proxy.registerItem(masterRegistry);

        itemGenetics = new ItemMisc(
                GeneticsItems.values()
        );
        ItemRegistration.register("misc", () -> itemGenetics);
        Genetics.proxy.registerItem(itemGenetics);

        itemSequencer = new ItemSequence();
        ItemRegistration.register("sequence", () -> itemSequencer);
        Genetics.proxy.registerItem(itemSequencer);

        itemPunnettSquare = new ItemPunnettSquare();
        ItemRegistration.register("punnett_square", () -> itemPunnettSquare);
        Genetics.proxy.registerItem(itemPunnettSquare);
    }


    @Override
    public void doInit() {
        RecipeUtil.addShapelessRecipe(
        		Constants.MOD_ID + ":dna_dye_from_glowstone",
                GeneticsItems.DNADye.get(8),
                Items.GLOWSTONE_DUST,
                Items.PURPLE_DYE
        );

        RecipeUtil.addRecipe(
        		Constants.MOD_ID + ":laboratory_casing",
                GeneticsItems.LaboratoryCasing.get(itemGenetics, 1),
                "iii",
                "iYi",
                "iii",
                'i', "ingotIron",
                'Y', ItemRegistration.STURDY_CASING.get()
        );

        RecipeUtil.addShapelessRecipe(
        		Constants.MOD_ID + ":dna_dye",
                GeneticsItems.DNADye.get(itemGenetics, 2),
                "dyePurple",
                "dyeMagenta",
                "dyePink"
        );

        RecipeUtil.addShapelessRecipe(
        		Constants.MOD_ID + ":fluorescent_dye",
                GeneticsItems.FluorescentDye.get(itemGenetics, 2),
                "dyeOrange",
                "dyeYellow",
                "dustGlowstone"
        );

        RecipeUtil.addShapelessRecipe(
        		Constants.MOD_ID + ":growth_medium",
                GeneticsItems.GrowthMedium.get(itemGenetics, 2),
                Items.BLACK_DYE,
                Items.SUGAR
        );

        RecipeUtil.addRecipe(
        		Constants.MOD_ID + ":empty_sequencer",
                GeneticsItems.EmptySequencer.get(itemGenetics, 1),
                " p ",
                "iGi",
                " p ",
                'i', "ingotGold",
                'G', Blocks.GLASS_PANE,
                'p', Items.PAPER
        );

        RecipeUtil.addRecipe(
        		Constants.MOD_ID + ":empty_serum",
                GeneticsItems.EMPTY_SERUM.get(itemGenetics, 1),
                " g ",
                " G ",
                "GGG",
                'g', "ingotGold",
                'G', Blocks.GLASS_PANE
        );

        RecipeUtil.addRecipe(
        		Constants.MOD_ID + ":empty_genome",
                GeneticsItems.EMPTY_GENOME.get(itemGenetics, 1),
                "sss",
                "sss",
                "sss",
                's', GeneticsItems.EMPTY_SERUM.get(itemGenetics, 1)
        );

        RecipeUtil.addRecipe(
        		Constants.MOD_ID + ":cylinder",
                EnumContainerType.CYLINDER.get(8),
                " g ",
                "g g",
                "   ",
                'g', Blocks.GLASS_PANE
        );

        RecipeUtil.addRecipe(
        		Constants.MOD_ID + ":integrated_circuit",
                GeneticsItems.IntegratedCircuit.get(itemGenetics, 1),
                "l g",
                " c ",
                "g l",
                'c', ItemRegistration.CIRCUIT_BOARDS.get(),
                'l', Items.BLUE_DYE,
                'g', "dustGlowstone"
        );

        RecipeUtil.addRecipe(
        		Constants.MOD_ID + ":integrated_casing",
                GeneticsItems.IntegratedCasing.get(itemGenetics, 1),
                "ccc",
                "cdc",
                "ccc",
                'c', GeneticsItems.IntegratedCircuit.get(itemGenetics, 1),
                'd', GeneticsItems.LaboratoryCasing.get(itemGenetics, 1)
        );

        RecipeUtil.addRecipe(
        		Constants.MOD_ID + ":integrated_cpu",
                GeneticsItems.IntegratedCPU.get(itemGenetics, 1),
                "ccc",
                "cdc",
                "ccc",
                'c', GeneticsItems.IntegratedCircuit.get(itemGenetics, 1),
                'd', Items.DIAMOND
        );

        RecipeManagers.carpenterManager.addRecipe(
                100,
                new FluidStack(
                        Fluids.WATER,
                        2000
                ),
                ItemStack.EMPTY,
                new ItemStack(database),
                "X#X",
                "YEY",
                "RDR",
                '#', Blocks.GLASS_PANE,
                'X', Items.DIAMOND,
                'Y', Items.DIAMOND,
                'R', Items.REDSTONE,
                'D', Items.ENDER_EYE,
                'E', Blocks.OBSIDIAN
        );

        RecipeUtil.addSmelting(
                new ItemStack(itemSequencer),
                GeneticsItems.EmptySequencer.get(itemGenetics, 1),
                0.0F
        );

        RecipeUtil.addSmelting(
                new ItemStack(itemSerum),
                GeneticsItems.EMPTY_SERUM.get(itemGenetics, 1),
                0.0F
        );

        RecipeUtil.addSmelting(
                new ItemStack(itemSerumArray),
                GeneticsItems.EMPTY_GENOME.get(itemGenetics, 1),
                0.0F
        );

        RecipeUtil.addRecipe(
        		Constants.MOD_ID + ":analyst",
                new ItemStack(analyst),
                " c ",
                "cac",
                " d ",
                'c', GeneticsItems.IntegratedCircuit.get(itemGenetics, 1),
                'a', ItemRegistration.PORTABLE_ALYZER.get(),
                'd', Items.DIAMOND
        );

        RegistryRecipe recipe =
                RegistryRecipe.create(registry, itemGenetics);

        LegacyRecipeRegistry.addRecipe(recipe);
    }

    @Override
    public void postInit() {
    }
}
