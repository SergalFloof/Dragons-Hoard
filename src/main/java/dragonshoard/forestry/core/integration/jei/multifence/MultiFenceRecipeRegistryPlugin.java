
package dragonshoard.forestry.core.integration.jei.multifence;

import dragonshoard.forestry.decor.multifence.FenceDescription;
import dragonshoard.forestry.decor.multifence.FenceType;
import dragonshoard.forestry.decor.multifence.MultiFenceManager;
import dragonshoard.forestry.decor.multifence.MultiFenceRecipePattern;\nimport dragonshoard.forestry.core.integration.jei.multifence.MultiFenceRecipeCategory;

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

        FenceDescription description =
                MultiFenceManager.getDescription(itemStack);

        switch (focus.getRole()) {
            case INPUT:
                boolean isPlank =
                        MultiFenceManager.getPlankMaterial(itemStack) != null;

                if (isPlank || description != null
                        && (!description.getFenceType().isEmbossed()
                        || !description.getFenceType().isSolid())) {
                    return Collections.singletonList(MultiFenceRecipeCategory.RECIPE_TYPE);
                }

                return Collections.emptyList();

            case OUTPUT:
                if (description != null) {
                    return Collections.singletonList(MultiFenceRecipeCategory.RECIPE_TYPE);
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
        if (!recipeCategory.getRecipeType().equals(MultiFenceRecipeCategory.RECIPE_TYPE)) {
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
        if (!recipeCategory.getRecipeType().equals(MultiFenceRecipeCategory.RECIPE_TYPE)) {
            return Collections.emptyList();
        }

        if (recipes.isEmpty()) {
            for (MultiFenceRecipePattern pattern : MultiFenceRecipePattern.VALUES) {
                recipes.add(new MultiFenceRecipeSizeWrapper(pattern));
            }

            for (int size = 0; size < 3; size++) {
                for (boolean solid : new boolean[]{false, true}) {
                    for (boolean embossed : new boolean[]{false, true}) {
                        FenceType fenceType =
                                new FenceType(size, solid, embossed);

                        recipes.add(
                                new MultiFenceRecipeEmbeddedWrapper(fenceType)
                        );

                        recipes.add(
                                new MultiFenceRecipeSolidWrapper(fenceType)
                        );
                    }
                }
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
            var plankMaterial =
                    MultiFenceManager.getPlankMaterial(ingredient);

            if (plankMaterial != null) {
                for (MultiFenceRecipePattern pattern : MultiFenceRecipePattern.VALUES) {
                    matchingRecipes.add(
                            new MultiFenceRecipeSizeWrapper(pattern, plankMaterial)
                    );
                }

                for (int size = 0; size < 3; size++) {
                    for (boolean solid : new boolean[]{false, true}) {
                        matchingRecipes.add(
                                new MultiFenceRecipeEmbeddedWrapper(
                                        plankMaterial,
                                        new FenceType(size, solid, false)
                                )
                        );
                    }
                }
            } else {
                FenceDescription description =
                        MultiFenceManager.getDescription(ingredient);

                if (description != null) {
                    if (!description.getFenceType().isEmbossed()) {
                        matchingRecipes.add(
                                new MultiFenceRecipeEmbeddedWrapper(description)
                        );
                    }

                    if (!description.getFenceType().isSolid()) {
                        matchingRecipes.add(
                                new MultiFenceRecipeSolidWrapper(description)
                        );
                    }
                }
            }
        } else if (focus.getRole() == RecipeIngredientRole.OUTPUT) {
            FenceDescription description =
                    MultiFenceManager.getDescription(ingredient);

            if (description != null) {
                FenceType fenceType = description.getFenceType();
                int size = fenceType.getSize();

                if (!fenceType.isEmbossed() && !fenceType.isSolid()) {
                    boolean sameMaterial =
                            description.getPrimaryMaterial()
                                    == description.getSecondaryMaterial();

                    int patternIndex = size * 2 + (sameMaterial ? 1 : 0);

                    matchingRecipes.add(
                            new MultiFenceRecipeSizeWrapper(
                                    MultiFenceRecipePattern.VALUES[patternIndex],
                                    description.getPrimaryMaterial(),
                                    description.getSecondaryMaterial()
                            )
                    );
                } else {
                    if (fenceType.isEmbossed()) {
                        matchingRecipes.add(
                                new MultiFenceRecipeEmbeddedWrapper(description)
                        );
                    }

                    if (fenceType.isSolid()) {
                        matchingRecipes.add(
                                new MultiFenceRecipeSolidWrapper(description)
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
