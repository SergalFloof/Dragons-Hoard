package dragonshoard.arboretum.factory.recipes.jei.squeezer;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.recipes.ISqueezerRecipe;
import dragonshoard.arboretum.api.recipes.RecipeManagers;
import dragonshoard.arboretum.factory.recipes.ISqueezerContainerRecipe;
import dragonshoard.arboretum.factory.recipes.SqueezerRecipeManager;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.world.item.ItemStack;

public final class SqueezerRecipeMaker {
    private SqueezerRecipeMaker() {
    }

    public static List<SqueezerRecipeWrapper> getSqueezerRecipes(IIngredientManager ingredientManager) {
        List<SqueezerRecipeWrapper> recipes = new ArrayList<>();

        if (RecipeManagers.squeezerManager != null) {
            for (ISqueezerRecipe recipe : RecipeManagers.squeezerManager.recipes()) {
                recipes.add(new SqueezerRecipeWrapper(recipe));
            }
        }

        for (ItemStack stack : ingredientManager.getAllIngredients(VanillaTypes.ITEM_STACK)) {
            ISqueezerContainerRecipe containerRecipe =
                    SqueezerRecipeManager.findMatchingContainerRecipe(stack);
            if (containerRecipe == null) {
                continue;
            }

            ISqueezerRecipe recipe = containerRecipe.getSqueezerRecipe(stack);
            if (recipe != null) {
                recipes.add(new SqueezerRecipeWrapper(recipe));
            }
        }

        return recipes;
    }
}
