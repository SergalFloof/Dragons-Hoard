
package dragonshoard.forestry.factory.recipes;

import dragonshoard.forestry.api.arboriculture.recipes.IBreweryManager;
import dragonshoard.forestry.api.arboriculture.recipes.IBreweryRecipe;

import dragonshoard.binnie.extratrees.items.ExtraTreeItems;
import dragonshoard.binnie.extratrees.machines.brewery.recipes.BrewedGrainRecipe;
import dragonshoard.binnie.extratrees.machines.brewery.recipes.BreweryCrafting;
import dragonshoard.binnie.extratrees.machines.brewery.recipes.BreweryRecipe;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class BreweryRecipeManager implements IBreweryManager {

    private static final Set<IBreweryRecipe> recipes = new HashSet<>();

    public static boolean isValidGrain(final ItemStack itemStack) {
        for (final IBreweryRecipe recipe : recipes) {
            if (recipe.isGrain(itemStack)) {
                return true;
            }
        }

        return false;
    }

    public static boolean isValidYeast(final ItemStack itemStack) {
        for (final IBreweryRecipe recipe : recipes) {
            if (ItemStack.isSameItemSameTags(recipe.getYeast(), itemStack)) {
                return true;
            }
        }

        return false;
    }

    public static void getOutput(
            final FluidStack stack,
            final NonNullList<FluidStack> outputFluids
    ) {
        final BreweryCrafting crafting = new BreweryCrafting(
                stack,
                ItemStack.EMPTY,
                null,
                ItemStack.EMPTY
        );

        for (final IBreweryRecipe recipe : recipes) {
            final FluidStack output = recipe.getOutput(crafting);

            if (output != null) {
                outputFluids.add(output);
            }
        }
    }

    @Nullable
    public static FluidStack getOutput(final BreweryCrafting crafting) {
        if (crafting.getInputFluid() != null && !crafting.getYeast().isEmpty()) {
            for (final IBreweryRecipe recipe : recipes) {
                final FluidStack output = recipe.getOutput(crafting);

                if (output != null) {
                    return output;
                }
            }
        }

        return null;
    }

    @Nullable
    public static IBreweryRecipe getRecipe(final BreweryCrafting crafting) {
        if (crafting.getInputFluid() != null && !crafting.getYeast().isEmpty()) {
            for (final IBreweryRecipe recipe : recipes) {
                if (recipe.getOutput(crafting) != null) {
                    return recipe;
                }
            }
        }

        return null;
    }

    public static boolean isValidIngredient(final ItemStack itemStack) {
        for (final IBreweryRecipe recipe : recipes) {
            if (recipe.isIngredient(itemStack)) {
                return true;
            }
        }

        return false;
    }

    public static boolean isValidInputLiquid(final FluidStack fluid) {
        for (final IBreweryRecipe recipe : recipes) {
            if (recipe.getInput().isFluidEqual(fluid)) {
                return true;
            }
        }

        return false;
    }

    public static boolean isValidOutputLiquid(final FluidStack fluid) {
        for (final IBreweryRecipe recipe : recipes) {
            if (recipe.getOutput().isFluidEqual(fluid)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void addRecipe(final FluidStack input, final FluidStack output) {
        this.addRecipe(input, output, ExtraTreeItems.YEAST.get(1));
    }

    @Override
    public void addRecipe(
            final FluidStack input,
            final FluidStack output,
            final ItemStack yeast
    ) {
        recipes.add(new BreweryRecipe(input, output, yeast));
    }

    @Override
    public void addGrainRecipe(
            final String grainOreName,
            final FluidStack output
    ) {
        this.addGrainRecipe(grainOreName, output, null);
    }

    @Override
    public void addGrainRecipe(
            final String grainOreName,
            final FluidStack output,
            @Nullable final String ingredientOreName
    ) {
        this.addGrainRecipe(
                grainOreName,
                output,
                ingredientOreName,
                ExtraTreeItems.YEAST.get(1)
        );
    }

    @Override
    public void addGrainRecipe(
            final String grainOreName,
            final FluidStack output,
            @Nullable final String ingredientOreName,
            final ItemStack yeast
    ) {
        recipes.add(new BrewedGrainRecipe(
                output,
                grainOreName,
                ingredientOreName,
                yeast
        ));
    }

    @Override
    public boolean addRecipe(final IBreweryRecipe recipe) {
        return recipes.add(recipe);
    }

    @Override
    public boolean removeRecipe(final IBreweryRecipe recipe) {
        return recipes.remove(recipe);
    }

    @Override
    public Collection<IBreweryRecipe> recipes() {
        return Collections.unmodifiableSet(recipes);
    }

    @Override
    public String toString() {
        return "Brewery";
    }
}
