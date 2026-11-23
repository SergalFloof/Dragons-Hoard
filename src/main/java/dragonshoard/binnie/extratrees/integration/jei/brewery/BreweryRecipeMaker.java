package dragonshoard.binnie.extratrees.integration.jei.brewery;



import java.util.ArrayList;
import java.util.List;

import dragonshoard.forestry.api.arboriculture.recipes.ExtraTreesRecipeManager;
import dragonshoard.forestry.api.arboriculture.recipes.IBreweryRecipe;

public class BreweryRecipeMaker {
	public static List<BreweryRecipeWrapper> create() {
		List<BreweryRecipeWrapper> recipes = new ArrayList<>();

		if (ExtraTreesRecipeManager.breweryManager == null) {
			return recipes;
		}

		for (IBreweryRecipe breweryRecipe : ExtraTreesRecipeManager.breweryManager.recipes()) {
			recipes.add(new BreweryRecipeWrapper(breweryRecipe));
		}

		return recipes;
	}
}
