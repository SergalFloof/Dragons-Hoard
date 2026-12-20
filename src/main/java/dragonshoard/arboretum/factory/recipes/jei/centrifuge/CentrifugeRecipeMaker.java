package dragonshoard.arboretum.factory.recipes.jei.centrifuge;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.recipes.ICentrifugeRecipe;
import dragonshoard.arboretum.api.recipes.RecipeManagers;

public final class CentrifugeRecipeMaker {

    private CentrifugeRecipeMaker() {
    }

    public static List<CentrifugeRecipeWrapper> getCentrifugeRecipes() {
        List<CentrifugeRecipeWrapper> recipes = new ArrayList<>();

        if (RecipeManagers.centrifugeManager == null) {
            return recipes;
        }

        for (ICentrifugeRecipe recipe : RecipeManagers.centrifugeManager.recipes()) {
            recipes.add(new CentrifugeRecipeWrapper(recipe));
        }

        return recipes;
    }
}
