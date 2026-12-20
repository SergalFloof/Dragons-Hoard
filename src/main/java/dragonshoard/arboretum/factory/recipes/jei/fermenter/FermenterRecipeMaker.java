package dragonshoard.arboretum.factory.recipes.jei.fermenter;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.recipes.IFermenterRecipe;
import dragonshoard.arboretum.api.recipes.IVariableFermentable;
import dragonshoard.arboretum.api.recipes.RecipeManagers;
import dragonshoard.arboretum.core.utils.LegacyOreTagUtil;

import java.util.Collection;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

public final class FermenterRecipeMaker {
    private FermenterRecipeMaker() {
    }

    public static List<FermenterRecipeWrapper> getFermenterRecipes(IIngredientManager ingredientManager) {
        List<FermenterRecipeWrapper> recipes = new ArrayList<>();
        if (RecipeManagers.fermenterManager == null) {
            return recipes;
        }

        Collection<ItemStack> knownItems = ingredientManager.getAllIngredients(VanillaTypes.ITEM_STACK);
        for (IFermenterRecipe recipe : RecipeManagers.fermenterManager.recipes()) {
            ItemStack resource = recipe.getResource();
            if (!resource.isEmpty()) {
                if (resource.getItem() instanceof IVariableFermentable) {
                    addVariableVariants(recipe, resource, knownItems, recipes);
                } else {
                    recipes.add(new FermenterRecipeWrapper(recipe, resource));
                }
                continue;
            }

            String oreName = recipe.getResourceOreName();
            ResourceLocation tagId = LegacyOreTagUtil.getLegacyOreTag(oreName);
            if (tagId == null) {
                continue;
            }

            TagKey<Item> tag = TagKey.create(Registries.ITEM, tagId);
            for (ItemStack candidate : knownItems) {
                if (candidate.is(tag)) {
                    recipes.add(new FermenterRecipeWrapper(recipe, candidate));
                }
            }
        }

        return recipes;
    }

    private static void addVariableVariants(
            IFermenterRecipe recipe,
            ItemStack resource,
            Collection<ItemStack> knownItems,
            List<FermenterRecipeWrapper> recipes) {
        boolean foundVariant = false;
        for (ItemStack candidate : knownItems) {
            if (candidate.getItem() == resource.getItem()) {
                recipes.add(new FermenterRecipeWrapper(recipe, candidate));
                foundVariant = true;
            }
        }
        if (!foundVariant) {
            recipes.add(new FermenterRecipeWrapper(recipe, resource));
        }
    }
}
