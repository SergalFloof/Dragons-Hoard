package dragonshoard.forestry.factory.recipes.jei.still;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.recipes.jei.ForestryRecipeCategory;
import dragonshoard.forestry.factory.ModuleFactory;
import dragonshoard.forestry.registration.BlockRegistration;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class StillRecipeCategory extends ForestryRecipeCategory<StillRecipeWrapper> {

    public static final RecipeType<StillRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(
                    "forestry",
                    "still",
                    StillRecipeWrapper.class
            );

    private final IDrawable tankOverlay;
    private final IDrawableAnimated progressBar;
    private final IDrawable icon;

    public StillRecipeCategory(IGuiHelper guiHelper) {
        super(
                guiHelper.createDrawable(
                        new ResourceLocation(
                                Constants.MOD_ID,
                                "textures/gui/still.png"
                        ),
                        34, 14, 108, 60
                ),
                "tile.for.still.name"
        );

        ResourceLocation texture = new ResourceLocation(
                Constants.MOD_ID,
                "textures/gui/still.png"
        );

        tankOverlay = guiHelper.createDrawable(texture, 176, 0, 16, 58);

        IDrawableStatic progressBarDrawable =
                guiHelper.createDrawable(texture, 176, 74, 4, 18);
        progressBar = guiHelper.createAnimatedDrawable(
                progressBarDrawable,
                20,
                IDrawableAnimated.StartDirection.BOTTOM,
                false
        );

        icon = guiHelper.createDrawableItemStack(
                new ItemStack(BlockRegistration.STILL.get())
        );
    }

    @Override
    public RecipeType<StillRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            StillRecipeWrapper recipe,
            IFocusGroup focuses) {
        builder.addInputSlot(1, 1)
                .setFluidRenderer(10000, false, 16, 58)
                .addIngredient(
                        VanillaTypes.FLUID_STACK,
                        recipe.getRecipe().getInput()
                );

        builder.addOutputSlot(91, 1)
                .setFluidRenderer(10000, false, 16, 58)
                .addIngredient(
                        VanillaTypes.FLUID_STACK,
                        recipe.getRecipe().getOutput()
                );
    }

    @Override
    public void draw(
            StillRecipeWrapper recipe,
            mezz.jei.api.gui.ingredient.IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY) {
        tankOverlay.draw(guiGraphics, 1, 1);
        tankOverlay.draw(guiGraphics, 91, 1);
        progressBar.draw(guiGraphics, 50, 3);
    }
}
