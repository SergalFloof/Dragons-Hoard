package dragonshoard.binnie.extratrees.integration.jei.distillery;


import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.forestry.api.arboriculture.recipes.ExtraTreesRecipeManager;
import dragonshoard.forestry.api.arboriculture.recipes.IDistilleryManager;
import dragonshoard.forestry.api.arboriculture.recipes.IDistilleryRecipe;

public class DistilleryRecipeMaker {
	public static List<DistilleryRecipeWrapper> create() {
		List<DistilleryRecipeWrapper> recipes = new ArrayList<>();

		IDistilleryManager distilleryManager = ExtraTreesRecipeManager.distilleryManager;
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
