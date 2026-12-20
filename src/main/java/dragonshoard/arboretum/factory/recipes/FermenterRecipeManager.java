
package dragonshoard.arboretum.factory.recipes;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.recipes.IFermenterManager;
import dragonshoard.arboretum.api.recipes.IFermenterRecipe;
import dragonshoard.arboretum.core.utils.ItemStackUtil;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;

public class FermenterRecipeManager implements IFermenterManager {

    private static final Set<IFermenterRecipe> recipes = new TreeSet<>();

    public static final Set<Fluid> recipeFluidInputs = new HashSet<>();
    public static final Set<Fluid> recipeFluidOutputs = new HashSet<>();

    @Override
    public void addRecipe(
            ItemStack resource,
            int fermentationValue,
            float modifier,
            FluidStack output,
            FluidStack liquid
    ) {
        IFermenterRecipe recipe = new FermenterRecipe(
                resource,
                fermentationValue,
                modifier,
                output.getFluid(),
                liquid
        );

        addRecipe(recipe);
    }

    @Override
    public void addRecipe(
            ItemStack resource,
            int fermentationValue,
            float modifier,
            FluidStack output
    ) {
        addRecipe(
                resource,
                fermentationValue,
                modifier,
                output,
                new FluidStack(Fluids.WATER, FluidType.BUCKET_VOLUME)
        );
    }

    @Override
    public void addRecipe(
            String resourceOreName,
            int fermentationValue,
            float modifier,
            FluidStack output,
            FluidStack liquid
    ) {
        IFermenterRecipe recipe = new FermenterRecipe(
                resourceOreName,
                fermentationValue,
                modifier,
                output.getFluid(),
                liquid
        );

        addRecipe(recipe);
    }

    @Override
    public void addRecipe(
            String resourceOreName,
            int fermentationValue,
            float modifier,
            FluidStack output
    ) {
        addRecipe(
                resourceOreName,
                fermentationValue,
                modifier,
                output,
                new FluidStack(Fluids.WATER, FluidType.BUCKET_VOLUME)
        );
    }

    @Nullable
    public static IFermenterRecipe findMatchingRecipe(
            ItemStack resource,
            FluidStack liquid
    ) {
        if (resource.isEmpty()) {
            return null;
        }

        for (IFermenterRecipe recipe : recipes) {
            if (matches(recipe, resource, liquid)) {
                return recipe;
            }
        }

        return null;
    }

    public static boolean matches(
            IFermenterRecipe recipe,
            ItemStack resource,
            FluidStack liquid
    ) {
        ItemStack requiredResource = recipe.getResource();

        if (!ItemStackUtil.isCraftingEquivalent(
                requiredResource,
                resource,
                recipe.getResourceOreName(),
                false
        )) {
            return false;
        }

        FluidStack requiredFluid = recipe.getFluidResource();

        return liquid.isFluidEqual(requiredFluid);
    }

    public static boolean isResource(ItemStack resource) {
        if (resource.isEmpty()) {
            return false;
        }

        for (IFermenterRecipe recipe : recipes) {
            if (ItemStackUtil.isCraftingEquivalent(
                    recipe.getResource(),
                    resource,
                    recipe.getResourceOreName(),
                    false
            )) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean addRecipe(IFermenterRecipe recipe) {
        FluidStack liquid = recipe.getFluidResource();
        recipeFluidInputs.add(liquid.getFluid());

        Fluid output = recipe.getOutput();
        recipeFluidOutputs.add(output);

        return recipes.add(recipe);
    }

    @Override
    public boolean removeRecipe(IFermenterRecipe recipe) {
        FluidStack liquid = recipe.getFluidResource();
        recipeFluidInputs.remove(liquid.getFluid());

        Fluid output = recipe.getOutput();
        recipeFluidOutputs.remove(output);

        return recipes.remove(recipe);
    }

    @Override
    public Set<IFermenterRecipe> recipes() {
        return Collections.unmodifiableSet(recipes);
    }
}
