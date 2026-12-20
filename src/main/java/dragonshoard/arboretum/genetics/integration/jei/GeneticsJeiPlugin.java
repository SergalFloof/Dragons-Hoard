
package dragonshoard.arboretum.genetics.integration.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.genetics.IItemChargeable;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.integration.jei.Drawables;
import dragonshoard.arboretum.genetics.integration.jei.database.DatabaseRecipeCategory;
import dragonshoard.arboretum.genetics.integration.jei.database.DatabaseRecipeMaker;
import dragonshoard.arboretum.genetics.integration.jei.genepool.GenepoolRecipeCategory;
import dragonshoard.arboretum.genetics.integration.jei.genepool.GenepoolRecipeMaker;
import dragonshoard.arboretum.genetics.integration.jei.genepool.GenepoolRecipeWrapper;
import dragonshoard.arboretum.genetics.integration.jei.incubator.IncubatorRecipeCategory;
import dragonshoard.arboretum.genetics.integration.jei.incubator.IncubatorRecipeWrapper;
import dragonshoard.arboretum.genetics.integration.jei.incubator.LarvaeIncubatorRecipeCategory;
import dragonshoard.arboretum.genetics.integration.jei.incubator.LarvaeIncubatorRecipeMaker;
import dragonshoard.arboretum.genetics.integration.jei.inoculator.InoculatorRecipeCategory;
import dragonshoard.arboretum.genetics.integration.jei.inoculator.InoculatorRecipeMaker;
import dragonshoard.arboretum.genetics.integration.jei.inoculator.InoculatorRecipeWrapper;
import dragonshoard.arboretum.genetics.integration.jei.inoculator.SplicerRecipeCategory;
import dragonshoard.arboretum.genetics.integration.jei.inoculator.SplicerRecipeWrapper;
import dragonshoard.arboretum.genetics.integration.jei.isolator.IsolatorRecipeCategory;
import dragonshoard.arboretum.genetics.integration.jei.isolator.IsolatorRecipeMaker;
import dragonshoard.arboretum.genetics.integration.jei.isolator.IsolatorRecipeWrapper;
import dragonshoard.arboretum.genetics.integration.jei.polymeriser.PolymeriserRecipeCategory;
import dragonshoard.arboretum.genetics.integration.jei.polymeriser.PolymeriserRecipeMaker;
import dragonshoard.arboretum.genetics.integration.jei.polymeriser.PolymeriserRecipeWrapper;
import dragonshoard.arboretum.genetics.integration.jei.sequencer.SequencerRecipeCategory;
import dragonshoard.arboretum.genetics.integration.jei.sequencer.SequencerRecipeMaker;
import dragonshoard.arboretum.genetics.integration.jei.sequencer.SequencerRecipeWrapper;
import dragonshoard.arboretum.genetics.machine.AdvGeneticMachine;
import dragonshoard.arboretum.genetics.machine.GeneticMachine;
import dragonshoard.arboretum.genetics.machine.LaboratoryMachine;
import dragonshoard.arboretum.genetics.machine.incubator.Incubator;
import dragonshoard.arboretum.genetics.modules.GeneticsModuleUIDs;
import dragonshoard.arboretum.genetics.modules.ModuleCore;

@JeiPlugin
public class GeneticsJeiPlugin implements IModPlugin {

	private static final ResourceLocation ID =
	        new ResourceLocation(Constants.MOD_ID, "jei");

    public static Drawables drawables;
    public static IGuiHelper guiHelper;

    public static final RecipeType<IncubatorRecipeWrapper> INCUBATOR_TYPE =
            RecipeType.create(
                    Constants.MOD_ID,
                    "incubator",
                    IncubatorRecipeWrapper.class
            );

    public static final RecipeType<IncubatorRecipeWrapper> LARVAE_INCUBATOR_TYPE =
            RecipeType.create(
            		Constants.MOD_ID,
                    "incubator_larvae",
                    IncubatorRecipeWrapper.class
            );

    public static final RecipeType<IsolatorRecipeWrapper> ISOLATOR_TYPE =
            RecipeType.create(
            		Constants.MOD_ID,
                    "isolator",
                    IsolatorRecipeWrapper.class
            );

    public static final RecipeType<PolymeriserRecipeWrapper> POLYMERISER_TYPE =
            RecipeType.create(
            		Constants.MOD_ID,
                    "polymeriser",
                    PolymeriserRecipeWrapper.class
            );

    public static final RecipeType<SequencerRecipeWrapper> SEQUENCER_TYPE =
            RecipeType.create(
            		Constants.MOD_ID,
                    "sequencer",
                    SequencerRecipeWrapper.class
            );

    public static final RecipeType<InoculatorRecipeWrapper> INOCULATOR_TYPE =
            RecipeType.create(
            		Constants.MOD_ID,
                    "inoculator",
                    InoculatorRecipeWrapper.class
            );

    public static final RecipeType<InoculatorRecipeWrapper> SPLICER_TYPE =
            RecipeType.create(
            		Constants.MOD_ID,
                    "splicer",
                    InoculatorRecipeWrapper.class
            );

    public static final RecipeType<GenepoolRecipeWrapper> GENEPOOL_TYPE =
            RecipeType.create(
            		Constants.MOD_ID,
                    "genepool",
                    GenepoolRecipeWrapper.class
            );

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        if (!isCoreEnabled()) {
            return;
        }

        IIngredientSubtypeInterpreter<ItemStack> chargeableInterpreter =
                (stack, context) -> {
                    if (!(stack.getItem() instanceof IItemChargeable chargeable)) {
                        return IIngredientSubtypeInterpreter.NONE;
                    }

                    boolean fullyCharged =
                            chargeable.getCharges(stack)
                                    == chargeable.getMaxCharges(stack);

                    String chargeState = fullyCharged
                            ? "charged"
                            : "uncharged";

                    ISpeciesRoot root =
                            chargeable.getSpeciesRoot(stack);

                    return root == null
                            ? chargeState
                            : chargeState + ":" + root.getUID();
                };

        registration.registerSubtypeInterpreter(
                ModuleCore.itemSequencer,
                chargeableInterpreter
        );

        registration.registerSubtypeInterpreter(
                ModuleCore.itemSerum,
                chargeableInterpreter
        );

        registration.registerSubtypeInterpreter(
                ModuleCore.itemSerumArray,
                chargeableInterpreter
        );
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        if (!isMachinesEnabled()) {
            return;
        }

        guiHelper = registration.getJeiHelpers().getGuiHelper();
        drawables = Drawables.getDrawables(guiHelper);

        registration.addRecipeCategories(
                new IncubatorRecipeCategory(),
                new LarvaeIncubatorRecipeCategory(),
                new IsolatorRecipeCategory(),
                new PolymeriserRecipeCategory(),
                new SequencerRecipeCategory(),
                new InoculatorRecipeCategory(),
                new SplicerRecipeCategory(),
                new GenepoolRecipeCategory(),
                new DatabaseRecipeCategory()
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (!isMachinesEnabled()) {
            return;
        }

        registration.addRecipes(
                INCUBATOR_TYPE,
                Incubator.getRecipes().stream()
                        .map(IncubatorRecipeWrapper::new)
                        .toList()
        );

        registration.addRecipes(
                LARVAE_INCUBATOR_TYPE,
                LarvaeIncubatorRecipeMaker.create(
                        Incubator.getLarvaeRecipe()
                ).stream()
                        .map(recipe -> (IncubatorRecipeWrapper) recipe)
                        .toList()
        );

        registration.addRecipes(
                ISOLATOR_TYPE,
                IsolatorRecipeMaker.create()
        );

        registration.addRecipes(
                POLYMERISER_TYPE,
                PolymeriserRecipeMaker.create(registration)
        );

        registration.addRecipes(
                SEQUENCER_TYPE,
                SequencerRecipeMaker.create()
        );

        List<InoculatorRecipeWrapper> inoculatorRecipes =
                InoculatorRecipeMaker.create();

        registration.addRecipes(
                INOCULATOR_TYPE,
                inoculatorRecipes.stream()
                        .filter(recipe -> !(recipe instanceof SplicerRecipeWrapper))
                        .toList()
        );

        registration.addRecipes(
                SPLICER_TYPE,
                inoculatorRecipes.stream()
                        .filter(SplicerRecipeWrapper.class::isInstance)
                        .toList()
        );

        registration.addRecipes(
                GENEPOOL_TYPE,
                GenepoolRecipeMaker.create()
        );

        registration.addRecipes(
                DatabaseRecipeCategory.RECIPE_TYPE,
                DatabaseRecipeMaker.create()
        );
    }

    @Override
    public void registerRecipeCatalysts(
            IRecipeCatalystRegistration registration
    ) {
        if (!isMachinesEnabled()) {
            return;
        }

        registration.addRecipeCatalyst(
                LaboratoryMachine.Incubator.get(1),
                INCUBATOR_TYPE,
                LARVAE_INCUBATOR_TYPE
        );

        registration.addRecipeCatalyst(
                GeneticMachine.Isolator.get(1),
                ISOLATOR_TYPE
        );

        registration.addRecipeCatalyst(
                GeneticMachine.Polymeriser.get(1),
                POLYMERISER_TYPE
        );

        registration.addRecipeCatalyst(
                GeneticMachine.Sequencer.get(1),
                SEQUENCER_TYPE
        );

        registration.addRecipeCatalyst(
                GeneticMachine.Inoculator.get(1),
                INOCULATOR_TYPE
        );

        registration.addRecipeCatalyst(
                AdvGeneticMachine.Splicer.get(1),
                SPLICER_TYPE
        );

        registration.addRecipeCatalyst(
                LaboratoryMachine.Genepool.get(1),
                GENEPOOL_TYPE
        );

        ItemStack database = new ItemStack(ModuleCore.database);

        registration.addRecipeCatalyst(
                database,
                DatabaseRecipeCategory.RECIPE_TYPE
        );

        ItemStack alternateDatabase = database.copy();
        alternateDatabase.setDamageValue(1);

        registration.addRecipeCatalyst(
                alternateDatabase,
                DatabaseRecipeCategory.RECIPE_TYPE
        );
    }

    private static boolean isCoreEnabled() {
        return ForestryAPI.moduleManager.isModuleEnabled(
                Constants.GENETICS_MOD_ID,
                GeneticsModuleUIDs.CORE
        );
    }

    private static boolean isMachinesEnabled() {
        return ForestryAPI.moduleManager.isModuleEnabled(
                Constants.GENETICS_MOD_ID,
                GeneticsModuleUIDs.MACHINES
        );
    }
}
