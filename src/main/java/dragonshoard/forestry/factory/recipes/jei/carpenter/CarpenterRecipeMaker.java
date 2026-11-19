package dragonshoard.forestry.factory.recipes.jei.carpenter;

import java.util.ArrayList;
import java.util.List;
import dragonshoard.forestry.api.recipes.ICarpenterRecipe;
import dragonshoard.forestry.api.recipes.RecipeManagers;

public final class CarpenterRecipeMaker {
    private CarpenterRecipeMaker() {
    }

    public static List<CarpenterRecipeWrapper> getCarpenterRecipes() {
        List<CarpenterRecipeWrapper> recipes = new ArrayList<>();
        if (RecipeManagers.carpenterManager != null) {
            for (ICarpenterRecipe recipe : RecipeManagers.carpenterManager.recipes()) {
                recipes.add(new CarpenterRecipeWrapper(recipe));
            }
        }
        return recipes;
    }
}
