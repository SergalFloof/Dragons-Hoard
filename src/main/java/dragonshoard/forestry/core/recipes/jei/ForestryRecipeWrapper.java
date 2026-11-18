package dragonshoard.forestry.core.recipes.jei;

/**
 * Base data holder for Forestry's custom JEI recipe displays.
 *
 * JEI 15 no longer uses IRecipeWrapper. Recipe ingredients are exposed by
 * each IRecipeCategory through its IRecipeLayoutBuilder implementation.
 */
public abstract class ForestryRecipeWrapper<R> {

    private final R recipe;

    protected ForestryRecipeWrapper(R recipe) {
        this.recipe = recipe;
    }

    public R getRecipe() {
        return recipe;
    }
}
