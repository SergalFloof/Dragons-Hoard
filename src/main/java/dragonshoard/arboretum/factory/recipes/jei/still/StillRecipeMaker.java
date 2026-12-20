package dragonshoard.arboretum.factory.recipes.jei.still;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.recipes.IStillRecipe;
import dragonshoard.arboretum.api.recipes.RecipeManagers;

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
