package dragonshoard.arboretum.core.recipes.jei;

import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;

/**
 * Shared presentation for Forestry's JEI recipe categories.
 *
 * JEI 15 uses recipe types and recipe-layout builders instead of the
 * legacy recipe-wrapper and ingredient-group APIs.
 */
public abstract class ForestryRecipeCategory<T> implements IRecipeCategory<T> {

    private final IDrawable background;
    private final Component title;

    protected ForestryRecipeCategory(
            IDrawable background,
            String translationKey) {
        this.background = background;
        this.title = Component.translatable(translationKey);
    }

    @Override
    public Component getTitle() {
        return title;
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return null;
    }
}
