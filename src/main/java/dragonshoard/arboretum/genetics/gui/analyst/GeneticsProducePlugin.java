
package dragonshoard.arboretum.genetics.gui.analyst;

import dragonshoard.arboretum.api.genetics.analyst.IProducePlugin;
import dragonshoard.arboretum.core.utils.ForestryRecipeUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;

import net.minecraftforge.fluids.FluidStack;

public class GeneticsProducePlugin implements IProducePlugin {

    @Override
    public void getFluids(
            ItemStack inputStack,
            NonNullList<FluidStack> outputFluids
    ) {
        ForestryRecipeUtil.getSqueezerFluidOutputs(inputStack, outputFluids);
    }

    @Override
    public void getFluids(
            FluidStack inputFluid,
            NonNullList<FluidStack> outputFluids
    ) {
    }

    @Override
    public void getItems(
            ItemStack inputStack,
            NonNullList<ItemStack> outputItems
    ) {
        ForestryRecipeUtil.getCentrifugeOutputs(inputStack, outputItems);
        ForestryRecipeUtil.getSqueezerOutputs(inputStack, outputItems);

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null) {
            return;
        }

        var recipeManager = minecraft.level.getRecipeManager();
        SimpleContainer container = new SimpleContainer(inputStack);

        // Smelting recipes
        for (SmeltingRecipe recipe :
                recipeManager.getRecipesFor(
                        RecipeType.SMELTING,
                        container,
                        minecraft.level
                )) {

            ItemStack smeltingResult =
                    recipe.getResultItem(minecraft.level.registryAccess());

            if (!smeltingResult.isEmpty()) {
                outputItems.add(smeltingResult);
            }
        }

        // Crafting recipes
        getCrafting(inputStack, outputItems);
    }

    /**
     * Gets recipes whose ingredients all match the supplied input stack.
     */
    private static void getCrafting(
            ItemStack inputStack,
            NonNullList<ItemStack> outputItems
    ) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null) {
            return;
        }

        var recipeManager = minecraft.level.getRecipeManager();

        for (Recipe<?> recipe : recipeManager.getRecipes()) {
            ItemStack recipeOutput =
                    recipe.getResultItem(minecraft.level.registryAccess());

            if (!recipeOutput.isEmpty() && matches(recipe, inputStack)) {
                outputItems.add(recipeOutput);
            }
        }
    }

    private static boolean matches(
            Recipe<?> recipe,
            ItemStack inputStack
    ) {
        NonNullList<Ingredient> ingredients = recipe.getIngredients();

        if (ingredients.isEmpty()) {
            return false;
        }

        for (Ingredient ingredient : ingredients) {
            if (!ingredient.test(inputStack)) {
                return false;
            }
        }

        return true;
    }
}
