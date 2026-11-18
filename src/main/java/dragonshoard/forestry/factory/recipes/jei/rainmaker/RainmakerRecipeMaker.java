package dragonshoard.forestry.factory.recipes.jei.rainmaker;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.forestry.api.fuels.FuelManager;
import dragonshoard.forestry.api.fuels.RainSubstrate;

public final class RainmakerRecipeMaker {

    private RainmakerRecipeMaker() {
    }

    public static List<RainmakerRecipeWrapper> getRecipes() {
        List<RainmakerRecipeWrapper> recipes = new ArrayList<>();

        if (FuelManager.rainSubstrate == null) {
            return recipes;
        }

        for (RainSubstrate substrate : FuelManager.rainSubstrate.values()) {
            recipes.add(new RainmakerRecipeWrapper(substrate));
        }

        return recipes;
    }
}
