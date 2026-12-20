package dragonshoard.arboretum.factory.integration.jei.brewery;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.arboriculture.recipes.IBreweryRecipe;
import dragonshoard.arboretum.api.recipes.RecipeManagers;

public class BreweryRecipeMaker {
	public static List<BreweryRecipeWrapper> create() {
		List<BreweryRecipeWrapper> recipes = new ArrayList<>();

		if (RecipeManagers.breweryManager == null) {
			return recipes;
		}

		for (IBreweryRecipe breweryRecipe : RecipeManagers.breweryManager.recipes()) {
			recipes.add(new BreweryRecipeWrapper(breweryRecipe));
		}

		return recipes;
	}
}
