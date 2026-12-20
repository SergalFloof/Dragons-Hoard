package dragonshoard.arboretum.arboriculture.charcoal.jei;

import dragonshoard.arboretum.api.arboriculture.ICharcoalPileWall;
import dragonshoard.arboretum.core.config.Constants;
import mezz.jei.api.recipe.RecipeType;

/**
 * Shared recipe type for the charcoal pile wall display.
 *
 * Registration is performed by the main Dragons Hoard JEI plugin.
 */
public final class CharcoalJeiRecipeType {

    public static final RecipeType<ICharcoalPileWall> RECIPE_TYPE =
            RecipeType.create(
            		Constants.MOD_ID,
                    "charcoal.pile",
                    ICharcoalPileWall.class
            );

    private CharcoalJeiRecipeType() {
    }
}
