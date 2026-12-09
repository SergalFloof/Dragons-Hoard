package dragonshoard.forestry.factory.recipes.jei.bottler;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.recipes.jei.ForestryRecipeCategory;
import dragonshoard.forestry.registration.BlockRegistration;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class BottlerRecipeCategory extends ForestryRecipeCategory<BottlerRecipeWrapper> {
    public static final RecipeType<BottlerRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(Constants.MOD_ID, "bottler", BottlerRecipeWrapper.class);

    private final IDrawable slot;
    private final IDrawable tank;
    private final IDrawable arrow;
    private final IDrawable tankOverlay;
    private final IDrawable icon;

    public BottlerRecipeCategory(IGuiHelper guiHelper) {
        super(guiHelper.createBlankDrawable(62, 60), "block.dragonshoard.forestry.bottler");
        ResourceLocation texture = new ResourceLocation(
                Constants.MOD_ID, "textures/gui/bottler.png");
        slot = guiHelper.getSlotDrawable();
        tank = guiHelper.createDrawable(texture, 79, 13, 18, 60);
        arrow = guiHelper.createDrawable(texture, 20, 25, 12, 8);
        tankOverlay = guiHelper.createDrawable(texture, 176, 0, 16, 58);
        icon = guiHelper.createDrawableItemStack(new ItemStack(BlockRegistration.BOTTLER.get()));
    }

    @Override
    public RecipeType<BottlerRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, BottlerRecipeWrapper recipe, IFocusGroup focuses) {
        if (recipe.isFillRecipe()) {
            builder.addInputSlot(44, 0).addItemStack(recipe.getInputStack());
            builder.addOutputSlot(44, 42).addItemStack(recipe.getOutputStack());
            builder.addInputSlot(23, 1)
                    .setFluidRenderer(10000, false, 16, 58)
                    .addIngredient(ForgeTypes.FLUID_STACK, recipe.getFluid());
        } else {
            builder.addInputSlot(0, 0).addItemStack(recipe.getInputStack());
            builder.addOutputSlot(0, 42).addItemStack(recipe.getOutputStack());
            builder.addOutputSlot(23, 1)
                    .setFluidRenderer(10000, false, 16, 58)
                    .addIngredient(ForgeTypes.FLUID_STACK, recipe.getFluid());
        }
    }

    @Override
    public void draw(BottlerRecipeWrapper recipe,
                     mezz.jei.api.gui.ingredient.IRecipeSlotsView slots,
                     GuiGraphics graphics, double mouseX, double mouseY) {
        slot.draw(graphics, 0, 0);
        arrow.draw(graphics, 3, 26);
        slot.draw(graphics, 0, 42);
        tank.draw(graphics, 22, 0);
        slot.draw(graphics, 44, 0);
        arrow.draw(graphics, 47, 26);
        slot.draw(graphics, 44, 42);
        tankOverlay.draw(graphics, 23, 1);
    }
}
