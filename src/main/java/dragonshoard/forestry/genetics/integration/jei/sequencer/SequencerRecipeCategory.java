
package dragonshoard.forestry.genetics.integration.jei.sequencer;

import dragonshoard.forestry.genetics.integration.jei.GeneticsJeiPlugin;
import dragonshoard.forestry.genetics.item.GeneticsItems;
import dragonshoard.forestry.genetics.machine.sequencer.SequencerLogic;
import dragonshoard.forestry.genetics.modules.ModuleCore;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class SequencerRecipeCategory implements IRecipeCategory<SequencerRecipeWrapper> {

    public static final RecipeType<SequencerRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(
                    "forestry",
                    "sequencing",
                    SequencerRecipeWrapper.class
            );

    private final IDrawable background;
    private final IDrawable arrow;
    private IDrawableAnimated arrowAnimated;

    public SequencerRecipeCategory() {
        this.background =
                GeneticsJeiPlugin.guiHelper.createBlankDrawable(72, 41);
        this.arrow = GeneticsJeiPlugin.drawables.getArrow();
    }

    @Override
    public RecipeType<SequencerRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Sequencing");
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
            SequencerRecipeWrapper recipe,
            IFocusGroup focuses
    ) {
        ItemStack input = recipe.getInput();

        builder.addInputSlot(0, 0)
                .addIngredient(VanillaTypes.ITEM_STACK, input);

        builder.addInputSlot(0, 21)
                .addIngredient(
                        VanillaTypes.ITEM_STACK,
                        GeneticsItems.FluorescentDye.get(1)
                );

        builder.addInputSlot(52, 0)
                .addIngredient(
                        VanillaTypes.ITEM_STACK,
                        new ItemStack(ModuleCore.database)
                );

        builder.addOutputSlot(52, 21)
                .addIngredient(
                        VanillaTypes.ITEM_STACK,
                        GeneticsItems.EmptySequencer.get(1)
                );

        int animationTime =
                (int) (100 * SequencerLogic.getSequenceStrength(input));

        arrowAnimated =
                GeneticsJeiPlugin.drawables.createArrowAnimated(animationTime);
    }

    @Override
    public void draw(
            SequencerRecipeWrapper recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        arrow.draw(guiGraphics, 28, 4);

        if (arrowAnimated != null) {
            arrowAnimated.draw(guiGraphics, 28, 4);
        }
    }
}
