package dragonshoard.binnie.extratrees.integration.jei.fruitpress;


import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import dragonshoard.forestry.api.arboriculture.recipes.ExtraTreesRecipeManager;
import dragonshoard.forestry.api.arboriculture.recipes.IFruitPressRecipe;

public class FruitPressRecipeMaker {
	public static List<FruitPressRecipeWrapper> create() {
		List<FruitPressRecipeWrapper> recipes = new ArrayList<>();

		if (ExtraTreesRecipeManager.fruitPressManager == null) {
			return recipes;
		}

		Collection<IFruitPressRecipe> fruitPressRecipes = ExtraTreesRecipeManager.fruitPressManager.recipes();
		for (IFruitPressRecipe recipe : fruitPressRecipes) {
			ItemStack fruit = recipe.getInput();
			FluidStack juice = recipe.getOutput();
			recipes.add(new FruitPressRecipeWrapper(fruit, juice));
		}

		return recipes;
	}
}
