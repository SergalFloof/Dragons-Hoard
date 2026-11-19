package dragonshoard.forestry.factory.recipes.jei.moistener;

import dragonshoard.forestry.api.fuels.MoistenerFuel;
import dragonshoard.forestry.api.recipes.IMoistenerRecipe;
import dragonshoard.forestry.core.recipes.jei.ForestryRecipeWrapper;

public class MoistenerRecipeWrapper extends ForestryRecipeWrapper<IMoistenerRecipe> {

    private final MoistenerFuel fuel;

    public MoistenerRecipeWrapper(IMoistenerRecipe recipe, MoistenerFuel fuel) {
        super(recipe);
        this.fuel = fuel;
    }

    public MoistenerFuel getFuel() {
        return fuel;
    }
}
