package dragonshoard.arboretum.api.recipes;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

/**
 * Provides an interface to the recipe manager of the carpenter.
 *
 * <p>The manager is initialized during Forestry's startup cycle. Recipes can be
 * added during mod initialization.
 *
 * <p>Accessible via {@link RecipeManagers}.
 *
 * <p>Only shaped recipes can be added currently.
 */
public interface ICarpenterManager extends ICraftingProvider<ICarpenterRecipe> {

    /**
     * Adds a shaped recipe to the carpenter.
     *
     * @param box       One item representing the required packaging, such as a carton or crate.
     *                  May be empty.
     * @param product   Crafting result.
     * @param materials Materials needed in the crafting matrix, using shaped-recipe notation.
     */
    void addRecipe(ItemStack box, ItemStack product, Object... materials);

    /**
     * Adds a shaped recipe to the carpenter.
     *
     * @param packagingTime Number of work cycles required to craft the recipe.
     * @param box           One item representing the required packaging. May be empty.
     * @param product       Crafting result.
     * @param materials     Materials needed in the crafting matrix, using shaped-recipe notation.
     */
    void addRecipe(int packagingTime, ItemStack box, ItemStack product, Object... materials);

    /**
     * Adds a shaped recipe to the carpenter.
     *
     * @param packagingTime Number of work cycles required to craft the recipe.
     * @param liquid        Fluid required in the carpenter's tank. May be null.
     * @param box           One item representing the required packaging. May be empty.
     * @param product       Crafting result.
     * @param materials     Materials needed in the crafting matrix, using shaped-recipe notation.
     */
    void addRecipe(
            int packagingTime,
            @Nullable FluidStack liquid,
            ItemStack box,
            ItemStack product,
            Object... materials);
}