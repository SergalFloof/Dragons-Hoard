
package dragonshoard.arboretum.factory.recipes;



import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.arboriculture.recipes.IDistilleryManager;
import dragonshoard.arboretum.api.arboriculture.recipes.IDistilleryRecipe;
import dragonshoard.arboretum.factory.machines.distillery.recipes.DistilleryRecipe;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DistilleryRecipeManager implements IDistilleryManager {

    private static final int LEVELS = 3;

    private static final List<Map<Fluid, IDistilleryRecipe>> recipes =
            new ArrayList<>();

    private static final List<IDistilleryRecipe> recipeList =
            new ArrayList<>();

    static {
        for (int i = 0; i < LEVELS; i++) {
            recipes.add(new HashMap<>());
        }
    }

    @Nullable
    public static FluidStack getOutput(
            @Nullable final FluidStack fluid,
            final int level
    ) {
        if (fluid != null) {
            final Map<Fluid, IDistilleryRecipe> recipesForLevel =
                    recipes.get(level);

            final IDistilleryRecipe recipe =
                    recipesForLevel.get(fluid.getFluid());

            if (recipe != null) {
                return recipe.getOutput().copy();
            }
        }

        return null;
    }

    public static boolean isValidInputLiquid(final FluidStack fluid) {
        for (int i = 0; i < LEVELS; ++i) {
            final Map<Fluid, IDistilleryRecipe> recipesForLevel =
                    recipes.get(i);

            final IDistilleryRecipe recipe =
                    recipesForLevel.get(fluid.getFluid());

            if (recipe == null) {
                continue;
            }

            if (recipe.getInput().isFluidEqual(fluid)) {
                return true;
            }
        }

        return false;
    }

    public static boolean isValidOutputLiquid(final FluidStack fluid) {
        for (int i = 0; i < LEVELS; ++i) {
            final Map<Fluid, IDistilleryRecipe> recipesForLevel =
                    recipes.get(i);

            for (final IDistilleryRecipe recipe : recipesForLevel.values()) {
                if (recipe.getOutput().isFluidEqual(fluid)) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public boolean addRecipe(final IDistilleryRecipe recipe) {
        final Fluid input = recipe.getInput().getFluid();

        recipes.get(recipe.getLevel()).put(input, recipe);
        recipeList.add(recipe);

        return true;
    }

    @Override
    public boolean removeRecipe(final IDistilleryRecipe recipe) {
        final Fluid input = recipe.getInput().getFluid();

        final Map<Fluid, IDistilleryRecipe> recipeMap =
                recipes.get(recipe.getLevel());

        return recipeMap.remove(input, recipe)
                && recipeList.remove(recipe);
    }

    public void addRecipe(
            final FluidStack input,
            final FluidStack output,
            final int level
    ) {
        addRecipe(new DistilleryRecipe(input, output, level));
    }

    public Collection<IDistilleryRecipe> recipes(final int level) {
        final Map<Fluid, IDistilleryRecipe> recipesForLevel =
                recipes.get(level);

        return Collections.unmodifiableCollection(
                recipesForLevel.values()
        );
    }

    @Override
    public Collection<IDistilleryRecipe> recipes() {
        return recipeList;
    }
}
