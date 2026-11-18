package dragonshoard.forestry.factory.recipes.jei.carpenter;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.recipes.jei.ForestryRecipeCategory;
import dragonshoard.forestry.registration.BlockRegistration;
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

public class CarpenterRecipeCategory extends ForestryRecipeCategory<CarpenterRecipeWrapper> {
    public static final RecipeType<CarpenterRecipeWrapper> RECIPE_TYPE =
            RecipeType.create("forestry", "carpenter", CarpenterRecipeWrapper.class);

    private final IDrawable tankOverlay;
    private final IDrawableAnimated progressArrow;
    private final IDrawable icon;

    public CarpenterRecipeCategory(IGuiHelper guiHelper) {
        super(guiHelper.createDrawable(
                new ResourceLocation(Constants.MOD_ID, "textures/gui/carpenter.png"),
                9, 16, 158, 61), "tile.for.carpenter.name");

        ResourceLocation texture = new ResourceLocation(
                Constants.MOD_ID, "textures/gui/carpenter.png");
        IDrawableStatic arrow = guiHelper.createDrawable(texture, 176, 59, 4, 17);
        progressArrow = guiHelper.createAnimatedDrawable(
                arrow, 200, IDrawableAnimated.StartDirection.BOTTOM, false);
        tankOverlay = guiHelper.createDrawable(texture, 176, 0, 16, 58);
        icon = guiHelper.createDrawableItemStack(new ItemStack(BlockRegistration.CARPENTER.get()));
    }

    @Override
    public RecipeType<CarpenterRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CarpenterRecipeWrapper wrapper, IFocusGroup focuses) {
        var recipe = wrapper.getRecipe();
        var grid = recipe.getCraftingGridRecipe();

        if (!recipe.getBox().isEmpty()) {
            builder.addInputSlot(73, 3).addItemStack(recipe.getBox());
        }

        builder.addOutputSlot(70, 34).addItemStack(grid.getOutput());

        var ingredients = grid.getRawIngredients();
        int width = grid.getWidth();
        int height = grid.getHeight();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int index = x + y * width;
                if (index < ingredients.size() && !ingredients.get(index).isEmpty()) {
                    builder.addInputSlot(x * 18, 3 + y * 18)
                            .addItemStacks(ingredients.get(index));
                }
            }
        }

        var fluid = recipe.getFluidResource();
        if (fluid != null && !fluid.isEmpty()) {
            builder.addInputSlot(141, 1)
                    .setFluidRenderer(10000, false, 16, 58)
                    .addIngredient(ForgeTypes.FLUID_STACK, fluid);
        }
    }

    @Override
    public void draw(CarpenterRecipeWrapper recipe, mezz.jei.api.gui.ingredient.IRecipeSlotsView slots,
                     GuiGraphics graphics, double mouseX, double mouseY) {
        tankOverlay.draw(graphics, 141, 1);
        progressArrow.draw(graphics, 89, 34);
    }
}
