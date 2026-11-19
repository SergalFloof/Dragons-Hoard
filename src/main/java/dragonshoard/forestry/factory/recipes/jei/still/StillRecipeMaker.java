package dragonshoard.forestry.factory.recipes.jei.still;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.forestry.api.recipes.IStillRecipe;
import dragonshoard.forestry.api.recipes.RecipeManagers;

public final class StillRecipeMaker {

    private StillRecipeMaker() {
    }

    public static List<StillRecipeWrapper> getStillRecipes() {
        List<StillRecipeWrapper> recipes = new ArrayList<>();

        if (RecipeManagers.stillManager == null) {
            return recipes;
        }

        for (IStillRecipe recipe : RecipeManagers.stillManager.recipes()) {
            recipes.add(new StillRecipeWrapper(recipe));
        }

        return recipes;
    }
}
