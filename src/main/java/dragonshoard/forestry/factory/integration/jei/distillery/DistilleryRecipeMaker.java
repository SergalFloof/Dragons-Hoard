package dragonshoard.forestry.factory.integration.jei.distillery;

import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.forestry.api.arboriculture.recipes.IDistilleryManager;
import dragonshoard.forestry.api.arboriculture.recipes.IDistilleryRecipe;
import dragonshoard.forestry.api.recipes.RecipeManagers;

public class DistilleryRecipeMaker {
	public static List<DistilleryRecipeWrapper> create() {
		List<DistilleryRecipeWrapper> recipes = new ArrayList<>();

		IDistilleryManager distilleryManager = RecipeManagers.distilleryManager;
		if (distilleryManager == null) {
			return recipes;
		}

		for (int level = 0; level < 3; level++) {
			for (IDistilleryRecipe recipe : distilleryManager.recipes(level)) {
				FluidStack input = recipe.getInput();
				FluidStack output = recipe.getOutput();
				recipes.add(new DistilleryRecipeWrapper(level, input, output));
			}
		}

		return recipes;
	}
}
