
package dragonshoard.forestry.genetics.integration.jei.inoculator;

import mezz.jei.api.recipe.RecipeType;
import net.minecraft.network.chat.Component;

public class SplicerRecipeCategory extends InoculatorRecipeCategory {

    public static final RecipeType<InoculatorRecipeWrapper> RECIPE_TYPE =
            RecipeType.create("forestry", "splicing", InoculatorRecipeWrapper.class);

    public SplicerRecipeCategory() {
        super(true);
    }

    @Override
    public RecipeType<InoculatorRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Splicing");
    }
}
