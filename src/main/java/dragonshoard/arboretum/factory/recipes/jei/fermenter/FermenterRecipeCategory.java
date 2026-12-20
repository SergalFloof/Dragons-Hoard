package dragonshoard.arboretum.factory.recipes.jei.fermenter;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.recipes.jei.ForestryRecipeCategory;
import dragonshoard.arboretum.registration.BlockRegistration;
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

public class FermenterRecipeCategory extends ForestryRecipeCategory<FermenterRecipeWrapper> {
    public static final RecipeType<FermenterRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(Constants.MOD_ID, "fermenter", FermenterRecipeWrapper.class);

    private final IDrawable tankOverlay;
    private final IDrawableAnimated fermentProgress;
    private final IDrawableAnimated fuelProgress;
    private final IDrawable icon;

    public FermenterRecipeCategory(IGuiHelper guiHelper) {
        super(guiHelper.createDrawable(
                new ResourceLocation(Constants.ASSETS, "textures/gui/fermenter.png"),
                34, 18, 108, 60), "block.dragonshoard.forestry.fermenter");
        ResourceLocation texture = new ResourceLocation(
                Constants.MOD_ID, "textures/gui/fermenter.png");
        IDrawableStatic ferment = guiHelper.createDrawable(texture, 176, 60, 4, 18);
        IDrawableStatic fuel = guiHelper.createDrawable(texture, 176, 78, 4, 18);
        fermentProgress = guiHelper.createAnimatedDrawable(
                ferment, 40, IDrawableAnimated.StartDirection.BOTTOM, false);
        fuelProgress = guiHelper.createAnimatedDrawable(
                fuel, 80, IDrawableAnimated.StartDirection.BOTTOM, false);
        tankOverlay = guiHelper.createDrawable(texture, 192, 0, 16, 58);
        icon = guiHelper.createDrawableItemStack(new ItemStack(BlockRegistration.FERMENTER.get()));
    }

    @Override
    public RecipeType<FermenterRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FermenterRecipeWrapper recipe, IFocusGroup focuses) {
        builder.addInputSlot(50, 4).addItemStack(recipe.getFermentable());
        if (!recipe.getFuelInputs().isEmpty()) {
            builder.addInputSlot(40, 38).addItemStacks(recipe.getFuelInputs());
        }

        builder.addInputSlot(1, 1)
                .setFluidRenderer(3000, false, 16, 58)
                .addIngredient(ForgeTypes.FLUID_STACK, recipe.getFluidInput());
        builder.addOutputSlot(91, 1)
                .setFluidRenderer(3000, false, 16, 58)
                .addIngredient(ForgeTypes.FLUID_STACK, recipe.getFluidOutput());
    }

    @Override
    public void draw(FermenterRecipeWrapper recipe,
                     mezz.jei.api.gui.ingredient.IRecipeSlotsView slots,
                     GuiGraphics graphics, double mouseX, double mouseY) {
        tankOverlay.draw(graphics, 1, 1);
        tankOverlay.draw(graphics, 91, 1);
        fermentProgress.draw(graphics, 40, 14);
        fuelProgress.draw(graphics, 64, 28);
    }
}
