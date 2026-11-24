
package dragonshoard.forestry.genetics.integration.jei.isolator;

import dragonshoard.forestry.genetics.integration.jei.GeneticsJeiPlugin;
import dragonshoard.forestry.genetics.machine.isolator.IsolatorLogic;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fluids.FluidType;

public class IsolatorRecipeCategory implements IRecipeCategory<IsolatorRecipeWrapper> {

    public static final RecipeType<IsolatorRecipeWrapper> RECIPE_TYPE =
            RecipeType.create("forestry", "isolation", IsolatorRecipeWrapper.class);

    private final IDrawableAnimated arrowAnimated;

    public IsolatorRecipeCategory() {
        this.arrowAnimated = GeneticsJeiPlugin.drawables.createArrowAnimated(56);
    }

    @Override
    public RecipeType<IsolatorRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Gene Isolation");
    }

    @Override
    public IDrawable getBackground() {
        return GeneticsJeiPlugin.guiHelper.createBlankDrawable(130, 60);
    }

    @Override
    public IDrawable getIcon() {
        return null;
    }

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            IsolatorRecipeWrapper recipe,
            mezz.jei.api.recipe.IFocusGroup focuses
    ) {
        builder.addInputSlot(1, 1)
                .setFluidRenderer(
                        FluidType.BUCKET_VOLUME,
                        false,
                        16,
                        58
                )
                .addIngredient(ForgeTypes.FLUID_STACK, recipe.getEthanol());

        builder.addInputSlot(22, 0)
                .addIngredient(VanillaTypes.ITEM_STACK, recipe.getInput());

        builder.addInputSlot(42, 21)
                .addIngredient(VanillaTypes.ITEM_STACK, recipe.getEmptySequencer());

        builder.addInputSlot(22, 42)
                .addIngredient(VanillaTypes.ITEM_STACK, recipe.getEnzyme());

        builder.addOutputSlot(92, 21)
                .addIngredient(VanillaTypes.ITEM_STACK, recipe.getOutput());
    }

    @Override
    public void draw(
            IsolatorRecipeWrapper recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        IDrawable arrow = GeneticsJeiPlugin.drawables.getArrow();
        arrow.draw(guiGraphics, 69, 25);
        arrowAnimated.draw(guiGraphics, 69, 25);

        Minecraft minecraft = Minecraft.getInstance();
        String randomText = "(Random)";
        int textWidth = minecraft.font.width(randomText);

        guiGraphics.drawString(
                minecraft.font,
                randomText,
                102 - (textWidth / 2),
                45,
                0x808080
        );

        String lossText = String.format(
                "Loss: %.0f%%",
                IsolatorLogic.TARGET_LOSS_CHANCE * 100
        );

        guiGraphics.drawString(
                minecraft.font,
                lossText,
                42,
                0,
                0x808080
        );
    }
}
