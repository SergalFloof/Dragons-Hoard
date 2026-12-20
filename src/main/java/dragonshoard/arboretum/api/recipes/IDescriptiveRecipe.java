package dragonshoard.arboretum.api.recipes;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

/**
 * Replacement for IRecipe to provide better access to the expected crafting inputs.
 * It can be matched against regular containers instead of only crafting-specific
 * containers, and is useful for displaying crafting recipes.
 */
public interface IDescriptiveRecipe {

    /**
     * @return Width of the crafting ingredients in the crafting grid.
     */
    int getWidth();

    /**
     * @return Height of the crafting ingredients in the crafting grid.
     */
    int getHeight();

    /**
     * @return Ingredients for each crafting slot.
     * Each inner list represents the accepted item stacks for one slot.
     */
    NonNullList<NonNullList<ItemStack>> getRawIngredients();

    /**
     * @return Legacy ore dictionary names associated with this recipe.
     *         Migrate these to item tags in Minecraft 1.20.1.
     */
    @Deprecated
    NonNullList<String> getOreDicts();

    /**
     * Must not share a name with the modern recipe output method,
     * to avoid conflicts with classes implementing both interfaces.
     */
    ItemStack getOutput();
}