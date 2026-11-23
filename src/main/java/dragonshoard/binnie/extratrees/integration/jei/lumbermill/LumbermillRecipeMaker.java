
package dragonshoard.binnie.extratrees.integration.jei.lumbermill;

import dragonshoard.forestry.api.arboriculture.recipes.ExtraTreesRecipeManager;
import dragonshoard.forestry.api.arboriculture.recipes.ILumbermillManager;
import dragonshoard.forestry.api.arboriculture.recipes.ILumbermillRecipe;

import java.util.ArrayList;
import java.util.List;

public class LumbermillRecipeMaker {

    public static List<LumbermillRecipeWrapper> create() {
        List<LumbermillRecipeWrapper> recipes = new ArrayList<>();

        ILumbermillManager lumbermillManager =
                ExtraTreesRecipeManager.lumbermillManager;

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
