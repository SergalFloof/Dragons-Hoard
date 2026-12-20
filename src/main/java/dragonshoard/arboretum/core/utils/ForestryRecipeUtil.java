
package dragonshoard.arboretum.core.utils;

import dragonshoard.arboretum.api.recipes.ICentrifugeRecipe;
import dragonshoard.arboretum.api.recipes.ISqueezerRecipe;
import dragonshoard.arboretum.api.recipes.RecipeManagers;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public final class ForestryRecipeUtil {

    private ForestryRecipeUtil() {
    }

    public static void getCentrifugeOutputs(
            ItemStack inputStack,
            NonNullList<ItemStack> outputItems
    ) {
        for (ICentrifugeRecipe recipe : RecipeManagers.centrifugeManager.recipes()) {
            if (ItemStack.isSameItem(inputStack, recipe.getInput())) {
                outputItems.addAll(recipe.getAllProducts().keySet());
            }
        }
    }

    public static void getSqueezerOutputs(
            ItemStack inputStack,
            NonNullList<ItemStack> outputItems
    ) {
        for (ISqueezerRecipe recipe : RecipeManagers.squeezerManager.recipes()) {
            if (matches(recipe, inputStack)) {
                ItemStack remnants = recipe.getRemnants();

                if (!remnants.isEmpty()) {
                    outputItems.add(remnants);
                }
            }
        }
    }

    public static void getSqueezerFluidOutputs(
            ItemStack inputStack,
            NonNullList<FluidStack> outputFluids
    ) {
        for (ISqueezerRecipe recipe : RecipeManagers.squeezerManager.recipes()) {
            if (matches(recipe, inputStack)) {
                FluidStack fluidOutput = recipe.getFluidOutput();

                if (fluidOutput != null && !fluidOutput.isEmpty()) {
                    outputFluids.add(fluidOutput);
                }
            }
        }
    }

    private static boolean matches(
            ISqueezerRecipe recipe,
            ItemStack inputStack
    ) {
        for (ItemStack resource : recipe.getResources()) {
            if (ItemStack.isSameItem(inputStack, resource)) {
                return true;
            }
        }

        return false;
    }
}
