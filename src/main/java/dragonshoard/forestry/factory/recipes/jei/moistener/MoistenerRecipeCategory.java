package dragonshoard.forestry.factory.recipes.jei.moistener;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.recipes.jei.ForestryRecipeCategory;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.BlockRegistration;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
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
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;

public class MoistenerRecipeCategory
        extends ForestryRecipeCategory<MoistenerRecipeWrapper> {

    public static final RecipeType<MoistenerRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(
                    "forestry",
                    "moistener",
                    MoistenerRecipeWrapper.class
            );

    private final IDrawableAnimated arrow;
    private final IDrawableAnimated progressBar;
    private final IDrawable tankOverlay;
    private final IDrawable icon;

    public MoistenerRecipeCategory(IGuiHelper guiHelper) {
        super(
                guiHelper.createDrawable(
                        new ResourceLocation(
                                Constants.MOD_ID,
                                "textures/gui/moistener.png"
                        ),
                        15, 15, 145, 60
                ),
                "tile.for.moistener.name"
        );

        ResourceLocation texture = new ResourceLocation(
                Constants.MOD_ID,
                "textures/gui/moistener.png"
        );

        IDrawableStatic arrowFrame =
                guiHelper.createDrawable(texture, 176, 91, 29, 55);
        arrow = guiHelper.createAnimatedDrawable(
                arrowFrame,
                80,
                IDrawableAnimated.StartDirection.BOTTOM,
                false
        );

        IDrawableStatic progressFrame =
                guiHelper.createDrawable(texture, 176, 74, 16, 15);
        progressBar = guiHelper.createAnimatedDrawable(
                progressFrame,
                160,
                IDrawableAnimated.StartDirection.LEFT,
                false
        );

        tankOverlay = guiHelper.createDrawable(texture, 176, 0, 16, 58);
        icon = guiHelper.createDrawableItemStack(
                new ItemStack(BlockRegistration.MOISTENER.get())
        );
    }

    @Override
    public RecipeType<MoistenerRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            MoistenerRecipeWrapper wrapper,
            IFocusGroup focuses) {
        builder.addInputSlot(127, 3)
                .addItemStack(wrapper.getRecipe().getResource());

        builder.addInputSlot(23, 42)
                .addItemStack(wrapper.getFuel().getItem());

        builder.addOutputSlot(127, 39)
                .addItemStack(wrapper.getRecipe().getProduct());

        builder.addOutputSlot(89, 21)
                .addItemStack(wrapper.getFuel().getProduct());

        FluidStack water = new FluidStack(
                Fluids.WATER,
                wrapper.getRecipe().getTimePerItem() / 4
        );

        builder.addInputSlot(1, 1)
                .setFluidRenderer(10000, false, 16, 58)
                .addIngredient(ForgeTypes.FLUID_STACK, water);
    }

    @Override
    public void draw(
            MoistenerRecipeWrapper recipe,
            mezz.jei.api.gui.ingredient.IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY) {
        arrow.draw(guiGraphics, 78, 2);
        progressBar.draw(guiGraphics, 109, 22);
        tankOverlay.draw(guiGraphics, 1, 1);
    }
}
