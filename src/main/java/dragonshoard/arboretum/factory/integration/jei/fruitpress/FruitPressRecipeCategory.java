
package dragonshoard.arboretum.factory.integration.jei.fruitpress;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.integration.jei.ForestryJeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fluids.FluidType;

public class FruitPressRecipeCategory implements IRecipeCategory<FruitPressRecipeWrapper> {

    public static final RecipeType<FruitPressRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(
            		Constants.MOD_ID,
                    "fruit_press",
                    FruitPressRecipeWrapper.class
            );

    private final IDrawable background;
    private final IDrawable arrow;
    private final IDrawableAnimated arrowAnimated;
    private final IDrawable tank;
    private final IDrawable tankOverlay;
    private final IDrawable slot;

    public FruitPressRecipeCategory() {
        this.background =
                ForestryJeiPlugin.guiHelper.createBlankDrawable(74, 60);

        this.arrow = ForestryJeiPlugin.drawables.getArrow();
        this.arrowAnimated =
                ForestryJeiPlugin.drawables.createArrowAnimated(56);

        this.tank = ForestryJeiPlugin.drawables.getTank();
        this.tankOverlay = ForestryJeiPlugin.drawables.getTankOverlay();
        this.slot = ForestryJeiPlugin.guiHelper.getSlotDrawable();
    }

    @Override
    public RecipeType<FruitPressRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Fruit Press");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return null;
    }

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            FruitPressRecipeWrapper recipe,
            IFocusGroup focuses
    ) {
        builder.addInputSlot(0, 22)
                .addIngredient(VanillaTypes.ITEM_STACK, recipe.getInput());

        builder.addOutputSlot(55, 1)
                .setFluidRenderer(
                        FluidType.BUCKET_VOLUME,
                        false,
                        16,
                        58
                )
                .addIngredient(ForgeTypes.FLUID_STACK, recipe.getOutput());
    }

    @Override
    public void draw(
            FruitPressRecipeWrapper recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        tank.draw(guiGraphics, 55, 1);
        tankOverlay.draw(guiGraphics, 55, 1);

        slot.draw(guiGraphics, 0, 22);

        arrow.draw(guiGraphics, 27, 26);
        arrowAnimated.draw(guiGraphics, 27, 26);
    }
}
