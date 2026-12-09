package dragonshoard.forestry.arboriculture.charcoal.jei;

import dragonshoard.forestry.api.arboriculture.ICharcoalPileWall;
import dragonshoard.forestry.core.config.Constants;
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
