package dragonshoard.forestry.factory.recipes.jei.fabricator;

import javax.annotation.Nullable;

import dragonshoard.forestry.api.recipes.IFabricatorRecipe;
import dragonshoard.forestry.api.recipes.IFabricatorSmeltingRecipe;
import dragonshoard.forestry.core.recipes.jei.ForestryRecipeWrapper;

public class FabricatorRecipeWrapper extends ForestryRecipeWrapper<Object> {

    public FabricatorRecipeWrapper(IFabricatorRecipe recipe) {
        super(recipe);
    }

    public FabricatorRecipeWrapper(IFabricatorSmeltingRecipe recipe) {
        super(recipe);
    }

    @Nullable
    public IFabricatorRecipe getFabricatorRecipe() {
        Object recipe = getRecipe();
        return recipe instanceof IFabricatorRecipe fabricatorRecipe
                ? fabricatorRecipe
                : null;
    }

    @Nullable
    public IFabricatorSmeltingRecipe getSmeltingRecipe() {
        Object recipe = getRecipe();
        return recipe instanceof IFabricatorSmeltingRecipe smeltingRecipe
                ? smeltingRecipe
                : null;
    }
}
