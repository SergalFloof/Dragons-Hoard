
package dragonshoard.forestry.genetics.integration.jei.incubator;

import mezz.jei.api.recipe.RecipeType;

import net.minecraft.network.chat.Component;

public class LarvaeIncubatorRecipeCategory extends IncubatorRecipeCategory {

    public static final RecipeType<IncubatorRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(
                    "forestry",
                    "incubation_larvae",
                    IncubatorRecipeWrapper.class
            );

    @Override
    public RecipeType<IncubatorRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Larvae Incubation");
    }
}
