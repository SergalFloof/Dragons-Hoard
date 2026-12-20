package dragonshoard.arboretum.core.integration.jei.multifence;

import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Display data for Forestry's dynamic multi-fence crafting recipes.
 *
 * These are JEI display wrappers, not vanilla crafting recipes.
 */
public interface IMultiFenceRecipeWrapper {

    List<List<ItemStack>> getInputs();

    List<ItemStack> getOutputs();

    int getWidth();

    int getHeight();
}
