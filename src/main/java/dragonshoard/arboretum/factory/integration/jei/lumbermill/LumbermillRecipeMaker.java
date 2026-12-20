
package dragonshoard.arboretum.factory.integration.jei.lumbermill;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.arboriculture.recipes.ILumbermillManager;
import dragonshoard.arboretum.api.arboriculture.recipes.ILumbermillRecipe;
import dragonshoard.arboretum.api.recipes.RecipeManagers;

public class LumbermillRecipeMaker {

    public static List<LumbermillRecipeWrapper> create() {
        List<LumbermillRecipeWrapper> recipes = new ArrayList<>();

        ILumbermillManager lumbermillManager =
        		RecipeManagers.lumbermillManager;

        if (lumbermillManager == null) {
            return recipes;
        }

        for (ILumbermillRecipe recipe : lumbermillManager.recipes()) {
            recipes.add(
                    new LumbermillRecipeWrapper(
                            recipe.getInput().copy(),
                            recipe.getOutput().copy()
                    )
            );
        }

        return recipes;
    }
}
