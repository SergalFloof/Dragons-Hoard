package dragonshoard.arboretum.factory.recipes.jei.squeezer;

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
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class SqueezerRecipeCategory extends ForestryRecipeCategory<SqueezerRecipeWrapper> {
    public static final RecipeType<SqueezerRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(Constants.MOD_ID, "squeezer", SqueezerRecipeWrapper.class);

    private final IDrawableAnimated arrow;
    private final IDrawable tankOverlay;
    private final IDrawable icon;

    public SqueezerRecipeCategory(IGuiHelper guiHelper) {
        super(guiHelper.createDrawable(
                new ResourceLocation(Constants.ASSETS, "textures/gui/squeezersocket.png"),
                9, 16, 158, 62), "block.dragonshoard.forestry.squeezer");
        ResourceLocation texture = new ResourceLocation(
                Constants.MOD_ID, "textures/gui/squeezersocket.png");
        IDrawableStatic arrowFrame = guiHelper.createDrawable(texture, 176, 60, 43, 18);
        arrow = guiHelper.createAnimatedDrawable(
                arrowFrame, 200, IDrawableAnimated.StartDirection.LEFT, false);
        tankOverlay = guiHelper.createDrawable(texture, 176, 0, 16, 58);
        icon = guiHelper.createDrawableItemStack(new ItemStack(BlockRegistration.SQUEEZER.get()));
    }

    @Override
    public RecipeType<SqueezerRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SqueezerRecipeWrapper wrapper, IFocusGroup focuses) {
        var recipe = wrapper.getRecipe();
        var inputs = recipe.getResources();
        for (int i = 0; i < Math.min(inputs.size(), 9); i++) {
            builder.addInputSlot(7 + (i % 3) * 18, 4 + (i / 3) * 18)
                    .addItemStack(inputs.get(i));
        }

        var remnants = recipe.getRemnants();
        if (!remnants.isEmpty()) {
            builder.addOutputSlot(87, 43)
                    .addItemStack(remnants)
                    .addRichTooltipCallback((slotView, tooltip) -> {
                        String chance = String.format("%.0f%%",
                                Math.max(0.0F, Math.min(1.0F, recipe.getRemnantsChance())) * 100.0F);
                        tooltip.add(Component.translatable("for.jei.chance", chance)
                                .withStyle(ChatFormatting.GRAY));
                    });
        }

        var fluid = recipe.getFluidOutput();
        if (fluid != null && !fluid.isEmpty()) {
            builder.addOutputSlot(113, 2)
                    .setFluidRenderer(10000, false, 16, 58)
                    .addIngredient(ForgeTypes.FLUID_STACK, fluid);
        }
    }

    @Override
    public void draw(SqueezerRecipeWrapper recipe,
                     mezz.jei.api.gui.ingredient.IRecipeSlotsView slots,
                     GuiGraphics graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, 67, 25);
        tankOverlay.draw(graphics, 113, 2);
    }
}
