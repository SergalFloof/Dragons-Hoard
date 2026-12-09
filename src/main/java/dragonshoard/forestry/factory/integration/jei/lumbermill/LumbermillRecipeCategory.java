
package dragonshoard.forestry.factory.integration.jei.lumbermill;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.integration.jei.ExtraTreesJeiPlugin;
import dragonshoard.forestry.factory.machines.lumbermill.LumbermillMachine;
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

public class LumbermillRecipeCategory implements IRecipeCategory<LumbermillRecipeWrapper> {

    public static final RecipeType<LumbermillRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(
            		Constants.MOD_ID,
                    "lumbermill",
                    LumbermillRecipeWrapper.class
            );

    private final IDrawable background;
    private final IDrawable tank;
    private final IDrawable tankOverlay;
    private final IDrawable slot;
    private final IDrawable arrow;
    private final IDrawableAnimated arrowAnimated;

    public LumbermillRecipeCategory() {
        this.background =
                ExtraTreesJeiPlugin.guiHelper.createBlankDrawable(130, 60);

        this.tank = ExtraTreesJeiPlugin.drawables.getTank();
        this.tankOverlay = ExtraTreesJeiPlugin.drawables.getTankOverlay();
        this.slot = ExtraTreesJeiPlugin.guiHelper.getSlotDrawable();

        this.arrow = ExtraTreesJeiPlugin.drawables.getArrow();
        this.arrowAnimated =
                ExtraTreesJeiPlugin.drawables.createArrowAnimated(56);
    }

    @Override
    public RecipeType<LumbermillRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Lumbermill");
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
            LumbermillRecipeWrapper recipe,
            IFocusGroup focuses
    ) {
        builder.addInputSlot(42, 21)
                .addIngredient(
                        VanillaTypes.ITEM_STACK,
                        recipe.getInputLog()
                );

        builder.addInputSlot(1, 1)
                .setFluidRenderer(
                        LumbermillMachine.TANK_WATER_CAPACITY,
                        false,
                        16,
                        58
                )
                .addIngredient(
                        ForgeTypes.FLUID_STACK,
                        recipe.getWater()
                );

        builder.addOutputSlot(112, 0)
                .addIngredient(
                        VanillaTypes.ITEM_STACK,
                        recipe.getBark()
                );

        builder.addOutputSlot(92, 21)
                .addIngredient(
                        VanillaTypes.ITEM_STACK,
                        recipe.getOutputPlanks()
                );

        builder.addOutputSlot(112, 42)
                .addIngredient(
                        VanillaTypes.ITEM_STACK,
                        recipe.getSawdust()
                );
    }

    @Override
    public void draw(
            LumbermillRecipeWrapper recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        tank.draw(guiGraphics, 1, 1);
        tankOverlay.draw(guiGraphics, 1, 1);

        slot.draw(guiGraphics, 42, 21);
        slot.draw(guiGraphics, 112, 0);
        slot.draw(guiGraphics, 92, 21);
        slot.draw(guiGraphics, 112, 42);

        arrow.draw(guiGraphics, 69, 25);
        arrowAnimated.draw(guiGraphics, 69, 25);
    }
}
