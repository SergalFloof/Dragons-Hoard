
package dragonshoard.arboretum.factory.recipes;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

import net.minecraftforge.fluids.FluidStack;
import dragonshoard.arboretum.api.recipes.ICarpenterManager;
import dragonshoard.arboretum.api.recipes.ICarpenterRecipe;
import dragonshoard.arboretum.api.recipes.IDescriptiveRecipe;
import dragonshoard.arboretum.core.recipes.RecipePair;
import dragonshoard.arboretum.core.recipes.RecipeUtil;
import dragonshoard.arboretum.core.recipes.ShapedRecipeCustom;
import dragonshoard.arboretum.core.utils.ItemStackUtil;
import dragonshoard.core.util.CoreItemStackUtil;

public class CarpenterRecipeManager implements ICarpenterManager {

    private static final Set<ICarpenterRecipe> recipes = new HashSet<>();
    private static final Set<Fluid> recipeFluids = new HashSet<>();

    @Override
    public void addRecipe(
            ItemStack box,
            ItemStack product,
            Object... materials) {
        addRecipe(5, null, box, product, materials);
    }

    @Override
    public void addRecipe(
            int packagingTime,
            ItemStack box,
            ItemStack product,
            Object... materials) {
        addRecipe(packagingTime, null, box, product, materials);
    }

    @Override
    public void addRecipe(
            int packagingTime,
            @Nullable FluidStack liquid,
            ItemStack box,
            ItemStack product,
            Object... materials) {

        ICarpenterRecipe recipe = new CarpenterRecipe(
                packagingTime,
                liquid,
                box,
                ShapedRecipeCustom.createShapedRecipe(product, materials));

        addRecipe(recipe);
    }

    @Nullable
    public static RecipePair<ICarpenterRecipe> findMatchingRecipe(
            @Nullable FluidStack liquid,
            ItemStack item,
            CraftingContainer inventoryCrafting) {

        for (ICarpenterRecipe recipe : recipes) {
            String[][] resourceDicts =
                    matches(recipe, liquid, item, inventoryCrafting);

            if (resourceDicts != null) {
                return new RecipePair<>(recipe, resourceDicts);
            }
        }

        return null;
    }

    @Nullable
    public static String[][] matches(
            @Nullable ICarpenterRecipe recipe,
            @Nullable FluidStack resource,
            ItemStack item,
            CraftingContainer inventoryCrafting){

        if (recipe == null) {
            return null;
        }

        FluidStack requiredFluid = recipe.getFluidResource();

        if (requiredFluid != null
                && (resource == null || !resource.containsFluid(requiredFluid))) {
            return null;
        }

        ItemStack requiredBox = recipe.getBox();

        if (!requiredBox.isEmpty()
                && !ItemStackUtil.isCraftingEquivalent(requiredBox, item)) {
            return null;
        }

        IDescriptiveRecipe internal = recipe.getCraftingGridRecipe();
        return RecipeUtil.matches(internal, inventoryCrafting);
    }

    public static boolean isBox(ItemStack resource) {
        if (resource.isEmpty()) {
            return false;
        }

        for (ICarpenterRecipe recipe : recipes) {
            ItemStack box = recipe.getBox();

            if (CoreItemStackUtil.isIdenticalItem(box, resource)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean addRecipe(ICarpenterRecipe recipe) {
        boolean added = recipes.add(recipe);

        if (added) {
            recipeFluids.clear();
        }

        return added;
    }

    @Override
    public boolean removeRecipe(ICarpenterRecipe recipe) {
        boolean removed = recipes.remove(recipe);

        if (removed) {
            recipeFluids.clear();
        }

        return removed;
    }

    public static Collection<ICarpenterRecipe> getRecipes(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return Collections.emptyList();
        }

        return recipes.stream()
                .filter(recipe -> {
                    ItemStack output =
                            recipe.getCraftingGridRecipe().getOutput();

                    return CoreItemStackUtil.isIdenticalItem(itemStack, output);
                })
                .collect(Collectors.toList());
    }

    public static Set<Fluid> getRecipeFluids() {
        if (recipeFluids.isEmpty()) {
            for (ICarpenterRecipe recipe : recipes) {
                FluidStack fluidStack = recipe.getFluidResource();

                if (fluidStack != null && !fluidStack.isEmpty()) {
                    recipeFluids.add(fluidStack.getFluid());
                }
            }
        }

        return Collections.unmodifiableSet(recipeFluids);
    }

    @Override
    public Set<ICarpenterRecipe> recipes() {
        return Collections.unmodifiableSet(recipes);
    }
}
