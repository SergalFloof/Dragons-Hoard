
package dragonshoard.binnie.extratrees.integration.jei.multifence;

import dragonshoard.binnie.extratrees.blocks.decor.FenceDescription;
import dragonshoard.binnie.extratrees.blocks.decor.FenceType;
import dragonshoard.binnie.extratrees.blocks.decor.MultiFenceRecipePattern;
import dragonshoard.binnie.extratrees.wood.WoodManager;
import dragonshoard.binnie.extratrees.wood.planks.IPlankType;

import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.advanced.IRecipeManagerPlugin;
import mezz.jei.api.recipe.category.IRecipeCategory;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MultiFenceRecipeRegistryPlugin implements IRecipeManagerPlugin {

    private final List<Object> recipes = new ArrayList<>();

    @Override
    public <V> List<RecipeType<?>> getRecipeTypes(IFocus<V> focus) {
        Object ingredient = focus.getTypedValue().getIngredient();

        if (!(ingredient instanceof ItemStack itemStack)) {
            return Collections.emptyList();
        }

        FenceDescription desc;

        switch (focus.getRole()) {
            case INPUT:
                desc = WoodManager.getFenceDescription(itemStack);
                IPlankType plankType = WoodManager.getPlankType(itemStack);

                if (plankType != null
                        || desc != null
                        && (!desc.getFenceType().isEmbossed()
                        || !desc.getFenceType().isSolid())) {
                    return Collections.singletonList(RecipeTypes.CRAFTING);
                }

                return Collections.emptyList();

            case OUTPUT:
                desc = WoodManager.getFenceDescription(itemStack);

                if (desc != null) {
                    return Collections.singletonList(RecipeTypes.CRAFTING);
                }

                return Collections.emptyList();

            default:
                return Collections.emptyList();
        }
    }

    @Override
    public <T, V> List<T> getRecipes(
            IRecipeCategory<T> recipeCategory,
            IFocus<V> focus
    ) {
        if (!recipeCategory.getRecipeType().equals(RecipeTypes.CRAFTING)) {
            return Collections.emptyList();
        }

        Object ingredient = focus.getTypedValue().getIngredient();

        if (!(ingredient instanceof ItemStack itemStack)) {
            return Collections.emptyList();
        }

        return castRecipes(getRecipesForFocus(focus, itemStack));
    }

    @Override
    public <T> List<T> getRecipes(IRecipeCategory<T> recipeCategory) {
        if (!recipeCategory.getRecipeType().equals(RecipeTypes.CRAFTING)) {
            return Collections.emptyList();
        }

        if (recipes.isEmpty()) {
            for (MultiFenceRecipePattern pattern : MultiFenceRecipePattern.VALUES) {
                recipes.add(new MultiFenceRecipeSizeWrapper(pattern));
            }

            for (FenceType fenceType : FenceType.getValues()) {
                recipes.add(new MultiFenceRecipeEmbeddedWrapper(fenceType));
                recipes.add(new MultiFenceRecipeSolidWrapper(fenceType));
            }
        }

        return castRecipes(recipes);
    }

    private List<Object> getRecipesForFocus(
            IFocus<?> focus,
            ItemStack ingredient
    ) {
        List<Object> matchingRecipes = new ArrayList<>();

        if (focus.getRole() == RecipeIngredientRole.INPUT) {
            IPlankType plankType = WoodManager.getPlankType(ingredient);

            if (plankType != null) {
                for (MultiFenceRecipePattern pattern : MultiFenceRecipePattern.VALUES) {
                    matchingRecipes.add(
                            new MultiFenceRecipeSizeWrapper(pattern, plankType)
                    );
                }

                for (int size = 0; size < 3; size++) {
                    for (boolean solid : new boolean[]{false, true}) {
                        matchingRecipes.add(
                                new MultiFenceRecipeEmbeddedWrapper(
                                        plankType,
                                        new FenceType(size, solid, false)
                                )
                        );
                    }
                }
            } else {
                FenceDescription desc =
                        WoodManager.getFenceDescription(ingredient);

                if (desc != null) {
                    if (!desc.getFenceType().isEmbossed()) {
                        matchingRecipes.add(
                                new MultiFenceRecipeEmbeddedWrapper(desc)
                        );
                    }

                    if (!desc.getFenceType().isSolid()) {
                        matchingRecipes.add(
                                new MultiFenceRecipeSolidWrapper(desc)
                        );
                    }
                }
            }
        } else if (focus.getRole() == RecipeIngredientRole.OUTPUT) {
            FenceDescription desc =
                    WoodManager.getFenceDescription(ingredient);

            if (desc != null) {
                int size = desc.getFenceType().getSize();

                if (!desc.getFenceType().isEmbossed()
                        && !desc.getFenceType().isSolid()) {

                    if (desc.getPlankType() == desc.getSecondaryPlankType()) {
                        matchingRecipes.add(
                                new MultiFenceRecipeSizeWrapper(
                                        MultiFenceRecipePattern.VALUES[size * 2 + 1],
                                        desc.getPlankType(),
                                        desc.getSecondaryPlankType()
                                )
                        );
                    } else {
                        matchingRecipes.add(
                                new MultiFenceRecipeSizeWrapper(
                                        MultiFenceRecipePattern.VALUES[size * 2],
                                        desc.getPlankType(),
                                        desc.getSecondaryPlankType()
                                )
                        );
                    }
                } else {
                    if (desc.getFenceType().isEmbossed()) {
                        matchingRecipes.add(
                                new MultiFenceRecipeEmbeddedWrapper(desc)
                        );
                    }

                    if (desc.getFenceType().isSolid()) {
                        matchingRecipes.add(
                                new MultiFenceRecipeSolidWrapper(desc)
                        );
                    }
                }
            }
        }

        return matchingRecipes;
    }

    @SuppressWarnings("unchecked")
    private static <T> List<T> castRecipes(List<?> recipes) {
        return (List<T>) (List<?>) recipes;
    }
}
