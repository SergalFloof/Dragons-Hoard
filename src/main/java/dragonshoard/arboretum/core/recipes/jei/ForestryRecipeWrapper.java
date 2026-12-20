package dragonshoard.arboretum.core.recipes.jei;

/**
 * Shared recipe holder used by Forestry's JEI 15 recipe categories.
 *
 * JEI 15 layouts read recipe data directly from this object instead of
 * implementing the legacy IRecipeWrapper ingredient-population API.
 */
public abstract class ForestryRecipeWrapper<T> {
    private final T recipe;

    protected ForestryRecipeWrapper(T recipe) {
        this.recipe = recipe;
    }

    public T getRecipe() {
        return recipe;
    }
}
