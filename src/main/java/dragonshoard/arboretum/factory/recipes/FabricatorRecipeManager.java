package dragonshoard.arboretum.factory.recipes;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

import net.minecraftforge.fluids.FluidStack;
import dragonshoard.arboretum.api.recipes.IFabricatorManager;
import dragonshoard.arboretum.api.recipes.IFabricatorRecipe;
import dragonshoard.arboretum.core.recipes.RecipePair;
import dragonshoard.arboretum.core.recipes.RecipeUtil;
import dragonshoard.arboretum.core.recipes.ShapedRecipeCustom;
import dragonshoard.arboretum.core.utils.ItemStackUtil;
import dragonshoard.arboretum.worktable.inventory.InventoryCraftingForestry;
import dragonshoard.core.util.CoreItemStackUtil;

public class FabricatorRecipeManager implements IFabricatorManager {

    private static final Set<IFabricatorRecipe> recipes = new HashSet<>();

    @Override
    public void addRecipe(ItemStack plan, FluidStack molten, ItemStack result, Object[] pattern) {
        ShapedRecipeCustom patternRecipe = new ShapedRecipeCustom(result, pattern);
        NonNullList<NonNullList<ItemStack>> ingredients = patternRecipe.getRawIngredients();

        IFabricatorRecipe recipe = new FabricatorRecipe(
                plan,
                molten,
                result,
                ingredients,
                patternRecipe.getOreDicts(),
                patternRecipe.getWidth(),
                patternRecipe.getHeight()
        );

        addRecipe(recipe);
    }

    @Nullable
    public static RecipePair<IFabricatorRecipe> findMatchingRecipe(
            ItemStack plan,
            InventoryCraftingForestry resources
    ) {
        ItemStack[][] gridResources = RecipeUtil.getResources(resources);

        for (IFabricatorRecipe recipe : recipes) {
            if (!recipe.getPlan().isEmpty()
                    && !ItemStackUtil.isCraftingEquivalent(recipe.getPlan(), plan)) {
                continue;
            }

            String[][] oreDicts = RecipeUtil.matches(
                    recipe.getIngredients(),
                    recipe.getOreDicts(),
                    recipe.getWidth(),
                    recipe.getHeight(),
                    gridResources
            );

            if (oreDicts != null) {
                return new RecipePair<>(recipe, oreDicts);
            }
        }

        return null;
    }

    public static boolean isPlan(ItemStack plan) {
        for (IFabricatorRecipe recipe : recipes) {
            if (CoreItemStackUtil.isIdenticalItemIgnoreCaps(recipe.getPlan(), plan)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean addRecipe(IFabricatorRecipe recipe) {
        return recipes.add(recipe);
    }

    @Override
    public boolean removeRecipe(IFabricatorRecipe recipe) {
        return recipes.remove(recipe);
    }

    @Override
    public Set<IFabricatorRecipe> recipes() {
        return Collections.unmodifiableSet(recipes);
    }

    public static Collection<IFabricatorRecipe> getRecipes(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return Collections.emptyList();
        }

        return recipes.stream()
                .filter(recipe -> CoreItemStackUtil.isIdenticalItem(
                        itemStack,
                        recipe.getRecipeOutput()
                ))
                .collect(Collectors.toList());
    }
}