package dragonshoard.arboretum.factory.integration.jei.fruitpress;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import dragonshoard.arboretum.api.arboriculture.recipes.IFruitPressRecipe;
import dragonshoard.arboretum.api.recipes.RecipeManagers;

public class FruitPressRecipeMaker {
	public static List<FruitPressRecipeWrapper> create() {
		List<FruitPressRecipeWrapper> recipes = new ArrayList<>();

		if (RecipeManagers.fruitPressManager == null) {
			return recipes;
		}

		Collection<IFruitPressRecipe> fruitPressRecipes = RecipeManagers.fruitPressManager.recipes();
		for (IFruitPressRecipe recipe : fruitPressRecipes) {
			ItemStack fruit = recipe.getInput();
			FluidStack juice = recipe.getOutput();
			recipes.add(new FruitPressRecipeWrapper(fruit, juice));
		}

		return recipes;
	}
}
