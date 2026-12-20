package dragonshoard.arboretum.api.recipes;

import java.util.Collection;

public interface IMachineRecipeManager<T extends IMachineRecipe> {

    /**
     * Add a new recipe to the recipe manager.
     *
     * @return true if the collection changed as a result of the call
     */
    boolean addRecipe(T recipe);

    /**
     * Remove a specific recipe from the recipe manager.
     *
     * @return true if an element was removed as a result of this call
     */
    boolean removeRecipe(T recipe);

    /**
     * @return an unmodifiable collection of all registered recipes
     */
    Collection<T> recipes();
}