package dragonshoard.forestry.factory.recipes.jei.fabricator;

import java.util.ArrayList;
import java.util.List;
import dragonshoard.forestry.api.recipes.IFabricatorRecipe;
import dragonshoard.forestry.api.recipes.RecipeManagers;

public final class FabricatorRecipeMaker {
    private FabricatorRecipeMaker() {
    }

    public static List<FabricatorRecipeWrapper> getFabricatorRecipes() {
        List<FabricatorRecipeWrapper> recipes = new ArrayList<>();
        if (RecipeManagers.fabricatorManager != null) {
            for (IFabricatorRecipe recipe : RecipeManagers.fabricatorManager.recipes()) {
                recipes.add(new FabricatorRecipeWrapper(recipe));
            }
        }
        return recipes;
    }
}
