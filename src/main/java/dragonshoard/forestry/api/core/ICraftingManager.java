package dragonshoard.forestry.api.core;

import java.util.Collection;

import dragonshoard.forestry.api.recipes.IMachineRecipe;

public interface ICraftingManager<T extends IMachineRecipe> {
	/**
	 * Add a new recipe to the crafting provider.
	 *
	 * @return <tt>true</tt> if this collection changed as a result of the call
	 */
	boolean addRecipe(T recipe);

	/**
	 * Remove a specific recipe from the crafting provider.
	 *
	 * @return <tt>true</tt> if an element was removed as a result of this call
	 */
	boolean removeRecipe(T recipe);

	/**
	 * @return an unmodifiable collection of all recipes registered to the crafting provider.
	 */
	Collection<T> recipes();
}
