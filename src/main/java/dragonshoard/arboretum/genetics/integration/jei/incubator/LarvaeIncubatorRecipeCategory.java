
package dragonshoard.arboretum.genetics.integration.jei.incubator;

import dragonshoard.arboretum.genetics.integration.jei.GeneticsJeiPlugin;
import mezz.jei.api.recipe.RecipeType;

import net.minecraft.network.chat.Component;

public class LarvaeIncubatorRecipeCategory extends IncubatorRecipeCategory {

    public static final RecipeType<IncubatorRecipeWrapper> RECIPE_TYPE =
    		GeneticsJeiPlugin.LARVAE_INCUBATOR_TYPE;

    @Override
    public RecipeType<IncubatorRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Larvae Incubation");
    }
}
