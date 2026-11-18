package dragonshoard.forestry.factory.recipes.jei.moistener;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.forestry.api.fuels.FuelManager;
import dragonshoard.forestry.api.fuels.MoistenerFuel;
import dragonshoard.forestry.api.recipes.IMoistenerRecipe;
import dragonshoard.forestry.api.recipes.RecipeManagers;

public final class MoistenerRecipeMaker {

    private MoistenerRecipeMaker() {
    }

    public static List<MoistenerRecipeWrapper> getMoistenerRecipes() {
        List<MoistenerRecipeWrapper> recipes = new ArrayList<>();

        if (RecipeManagers.moistenerManager == null
                || FuelManager.moistenerResource == null) {
            return recipes;
        }

        for (IMoistenerRecipe recipe : RecipeManagers.moistenerManager.recipes()) {
            for (MoistenerFuel fuel : FuelManager.moistenerResource.values()) {
                recipes.add(new MoistenerRecipeWrapper(recipe, fuel));
            }
        }

        return recipes;
    }
}
