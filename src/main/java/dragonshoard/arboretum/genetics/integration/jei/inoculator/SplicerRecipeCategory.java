
package dragonshoard.arboretum.genetics.integration.jei.inoculator;

import dragonshoard.arboretum.genetics.integration.jei.GeneticsJeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.network.chat.Component;

public class SplicerRecipeCategory extends InoculatorRecipeCategory {

    public static final RecipeType<InoculatorRecipeWrapper> RECIPE_TYPE =
    		GeneticsJeiPlugin.SPLICER_TYPE;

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
