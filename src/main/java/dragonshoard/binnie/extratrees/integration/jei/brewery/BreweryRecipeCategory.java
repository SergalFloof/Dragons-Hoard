
package dragonshoard.binnie.extratrees.integration.jei.brewery;

import dragonshoard.binnie.extratrees.integration.jei.ExtraTreesJeiPlugin;
import dragonshoard.binnie.extratrees.machines.brewery.BreweryMachine;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.constants.VanillaTypes;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidType;

public class BreweryRecipeCategory implements IRecipeCategory<BreweryRecipeWrapper> {

    public static final RecipeType<BreweryRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(
                    "extratrees",
                    "brewing",
                    BreweryRecipeWrapper.class
            );

    private final IDrawable background;
    private final IDrawable tank;
    private final IDrawable tankOverlay;
    private final IDrawableAnimated arrowAnimated;
    private final IDrawable arrow;

    public BreweryRecipeCategory() {
        this.background = ExtraTreesJeiPlugin.guiHelper.createBlankDrawable(130, 60);
        this.tank = ExtraTreesJeiPlugin.drawables.getTank();
        this.tankOverlay = ExtraTreesJeiPlugin.drawables.getTankOverlay();

        IDrawableStatic arrowDrawable = ExtraTreesJeiPlugin.guiHelper.createDrawable(
                new net.minecraft.resources.ResourceLocation("extratrees", "textures/gui/arrow.png"),
                0, 0, 24, 17
        );

        this.arrowAnimated = ExtraTreesJeiPlugin.drawables.createArrowAnimated(56);
        this.arrow = ExtraTreesJeiPlugin.drawables.getArrow();
    }

    @Override
    public RecipeType<BreweryRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Brewing");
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
            BreweryRecipeWrapper recipe,
            IFocusGroup focuses) {

        // Input fluid
        builder.addInputSlot(1, 1)
                .setFluidRenderer(FluidType.BUCKET_VOLUME, false, 16, 58)
                .addIngredient(
                        ForgeTypes.FLUID_STACK,
                        recipe.getRecipe().getInput()
                );

        // Output fluid
        builder.addOutputSlot(113, 1)
                .setFluidRenderer(FluidType.BUCKET_VOLUME, false, 16, 58)
                .addIngredient(
                        ForgeTypes.FLUID_STACK,
                        recipe.getRecipe().getOutput()
                );

        // Hops / primary ingredients
        builder.addInputSlot(21, 42)
                .addItemStacks(recipe.getRecipe().getIngredients());

        // Grain slots
        builder.addInputSlot(42, 0)
                .addItemStacks(recipe.getRecipe().getGrains());

        builder.addInputSlot(42, 21)
                .addItemStacks(recipe.getRecipe().getGrains());

        builder.addInputSlot(42, 42)
                .addItemStacks(recipe.getRecipe().getGrains());

        // Yeast
        builder.addInputSlot(63, 42)
                .addIngredient(
                        VanillaTypes.ITEM_STACK,
                        recipe.getRecipe().getYeast()
                );
    }

    @Override
    public void draw(
            BreweryRecipeWrapper recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY) {

        tank.draw(guiGraphics, 1, 1);
        tankOverlay.draw(guiGraphics, 1, 1);

        tank.draw(guiGraphics, 113, 1);
        tankOverlay.draw(guiGraphics, 113, 1);

        arrow.draw(guiGraphics, 90, 25);
        arrowAnimated.draw(guiGraphics, 90, 25);
    }
}
