package dragonshoard.arboretum.factory.recipes.jei.moistener;

import dragonshoard.arboretum.api.fuels.MoistenerFuel;
import dragonshoard.arboretum.api.recipes.IMoistenerRecipe;
import dragonshoard.arboretum.core.recipes.jei.ForestryRecipeWrapper;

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
