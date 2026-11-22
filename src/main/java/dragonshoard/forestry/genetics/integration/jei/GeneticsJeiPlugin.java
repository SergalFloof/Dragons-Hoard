package dragonshoard.forestry.genetics.integration.jei;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.integration.jei.Drawables;
import dragonshoard.forestry.genetics.api.IItemChargeable;
import dragonshoard.forestry.genetics.integration.jei.database.DatabaseRecipeCategory;
import dragonshoard.forestry.genetics.integration.jei.database.DatabaseRecipeMaker;
import dragonshoard.forestry.genetics.integration.jei.genepool.GenepoolRecipeCategory;
import dragonshoard.forestry.genetics.integration.jei.genepool.GenepoolRecipeMaker;
import dragonshoard.forestry.genetics.integration.jei.incubator.IncubatorRecipeCategory;
import dragonshoard.forestry.genetics.integration.jei.incubator.IncubatorRecipeWrapper;
import dragonshoard.forestry.genetics.integration.jei.incubator.LarvaeIncubatorRecipeCategory;
import dragonshoard.forestry.genetics.integration.jei.incubator.LarvaeIncubatorRecipeMaker;
import dragonshoard.forestry.genetics.integration.jei.inoculator.InoculatorRecipeCategory;
import dragonshoard.forestry.genetics.integration.jei.inoculator.InoculatorRecipeMaker;
import dragonshoard.forestry.genetics.integration.jei.inoculator.SplicerRecipeCategory;
import dragonshoard.forestry.genetics.integration.jei.isolator.IsolatorRecipeCategory;
import dragonshoard.forestry.genetics.integration.jei.isolator.IsolatorRecipeMaker;
import dragonshoard.forestry.genetics.integration.jei.polymeriser.PolymeriserRecipeCategory;
import dragonshoard.forestry.genetics.integration.jei.polymeriser.PolymeriserRecipeMaker;
import dragonshoard.forestry.genetics.integration.jei.sequencer.SequencerRecipeCategory;
import dragonshoard.forestry.genetics.integration.jei.sequencer.SequencerRecipeMaker;
import dragonshoard.forestry.genetics.machine.AdvGeneticMachine;
import dragonshoard.forestry.genetics.machine.GeneticMachine;
import dragonshoard.forestry.genetics.machine.LaboratoryMachine;
import dragonshoard.forestry.genetics.machine.incubator.IIncubatorRecipe;
import dragonshoard.forestry.genetics.machine.incubator.Incubator;
import dragonshoard.forestry.genetics.modules.GeneticsModuleUIDs;
import dragonshoard.forestry.genetics.modules.ModuleCore;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.IJeiHelpers;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.ISubtypeRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.Arrays;
import java.util.List;

@JEIPlugin
public class GeneticsJeiPlugin implements IModPlugin {
	public static IJeiHelpers jeiHelpers;
	public static IGuiHelper guiHelper;
	public static Drawables drawables;

	@Override
	public void registerItemSubtypes(ISubtypeRegistry subtypeRegistry) {
		if (!ForestryAPI.moduleManager.isModuleEnabled(Constants.GENETICS_MOD_ID, GeneticsModuleUIDs.CORE)) {
			return;
		}
		List<Item> chargeables = Arrays.asList(ModuleCore.itemSequencer, ModuleCore.itemSerum, ModuleCore.itemSerumArray);
		ChargeableSubtypeInterpreter chargeableSubtypeInterpreter = new ChargeableSubtypeInterpreter();
		for (Item chargeable : chargeables) {
			subtypeRegistry.registerSubtypeInterpreter(chargeable, chargeableSubtypeInterpreter);
		}
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registry) {
		if (!ForestryAPI.moduleManager.isModuleEnabled(Constants.GENETICS_MOD_ID, GeneticsModuleUIDs.MACHINES)) {
			return;
		}
		GeneticsJeiPlugin.jeiHelpers = registry.getJeiHelpers();
		GeneticsJeiPlugin.guiHelper = jeiHelpers.getGuiHelper();
		GeneticsJeiPlugin.drawables = Drawables.getDrawables(guiHelper);

		registry.addRecipeCategories(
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
	public void register(IModRegistry registry) {
		if (!ForestryAPI.moduleManager.isModuleEnabled(Constants.GENETICS_MOD_ID, GeneticsModuleUIDs.MACHINES)) {
			return;
		}
		registry.addRecipeCatalyst(LaboratoryMachine.Incubator.get(1), RecipeUids.INCUBATOR, RecipeUids.INCUBATOR_LARVAE);
		registry.addRecipeCatalyst(GeneticMachine.Isolator.get(1), RecipeUids.ISOLATOR);
		registry.addRecipeCatalyst(GeneticMachine.Polymeriser.get(1), RecipeUids.POLYMERISER);
		registry.addRecipeCatalyst(GeneticMachine.Sequencer.get(1), RecipeUids.SEQUENCER);
		registry.addRecipeCatalyst(GeneticMachine.Inoculator.get(1), RecipeUids.INOCULATOR);
		registry.addRecipeCatalyst(AdvGeneticMachine.Splicer.get(1), RecipeUids.SPLICER);
		registry.addRecipeCatalyst(LaboratoryMachine.Genepool.get(1), RecipeUids.GENEPOOL);
		registry.addRecipeCatalyst(new ItemStack(ModuleCore.database), RecipeUids.DATABASE);
		registry.addRecipeCatalyst(new ItemStack(ModuleCore.database, 1, 1), RecipeUids.DATABASE);

		registry.addRecipes(Incubator.getRecipes(), RecipeUids.INCUBATOR);
		registry.addRecipes(LarvaeIncubatorRecipeMaker.create(Incubator.getLarvaeRecipe()), RecipeUids.INCUBATOR);
		registry.addRecipes(IsolatorRecipeMaker.create(), RecipeUids.ISOLATOR);
		registry.addRecipes(PolymeriserRecipeMaker.create(), RecipeUids.POLYMERISER);
		registry.addRecipes(SequencerRecipeMaker.create(), RecipeUids.SEQUENCER);
		registry.addRecipes(InoculatorRecipeMaker.create(), RecipeUids.INOCULATOR);
		registry.addRecipes(GenepoolRecipeMaker.create(), RecipeUids.GENEPOOL);
		registry.addRecipes(DatabaseRecipeMaker.create(), RecipeUids.DATABASE);

		registry.handleRecipes(IIncubatorRecipe.class, IncubatorRecipeWrapper::new, RecipeUids.INCUBATOR);
	}

	private static class ChargeableSubtypeInterpreter implements ISubtypeRegistry.ISubtypeInterpreter {
		@Override
		public String apply(ItemStack itemStack) {
			Item item = itemStack.getItem();
			if (item instanceof IItemChargeable) {
				IItemChargeable itemChargeable = (IItemChargeable) item;
				boolean fullyCharged = (itemChargeable.getCharges(itemStack) == itemChargeable.getMaxCharges(itemStack));
				String info = fullyCharged ? "charged" : "uncharged";
				ISpeciesRoot root = itemChargeable.getSpeciesRoot(itemStack);
				if (root != null) {
					return info + ':' + root.getUID();
				}
			}

			return ISubtypeRegistry.ISubtypeInterpreter.NONE;
		}
	}
}
