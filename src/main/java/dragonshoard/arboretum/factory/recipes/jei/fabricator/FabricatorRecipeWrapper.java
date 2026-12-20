package dragonshoard.arboretum.factory.recipes.jei.fabricator;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.recipes.IFabricatorRecipe;
import dragonshoard.arboretum.api.recipes.IFabricatorSmeltingRecipe;
import dragonshoard.arboretum.core.recipes.jei.ForestryRecipeWrapper;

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
