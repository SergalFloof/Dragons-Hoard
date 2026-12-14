package dragonshoard.forestry.core.integration.jei.multifence;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.integration.jei.ForestryJeiPlugin;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class MultiFenceRecipeCategory
        implements IRecipeCategory<IMultiFenceRecipeWrapper> {

    public static final RecipeType<IMultiFenceRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(
                    Constants.MOD_ID,
                    "multifence",
                    IMultiFenceRecipeWrapper.class
            );

    private static final int INPUT_X = 4;
    private static final int INPUT_Y = 4;
    private static final int SLOT_SIZE = 18;
    private static final int OUTPUT_X = 104;
    private static final int OUTPUT_Y = 22;

    private final IDrawable background;
    private final IDrawable slot;

    public MultiFenceRecipeCategory() {
        this.background =
                ForestryJeiPlugin.guiHelper.createBlankDrawable(130, 62);
        this.slot = ForestryJeiPlugin.guiHelper.getSlotDrawable();
    }

    @Override
    public RecipeType<IMultiFenceRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.forestry.multifence");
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
            IMultiFenceRecipeWrapper recipe,
            IFocusGroup focuses
    ) {
        List<List<ItemStack>> inputs = recipe.getInputs();

        for (int index = 0; index < inputs.size(); index++) {
            List<ItemStack> ingredients = nonEmpty(inputs.get(index));
            if (ingredients.isEmpty()) {
                continue;
            }

            int x = INPUT_X + (index % recipe.getWidth()) * SLOT_SIZE;
            int y = INPUT_Y + (index / recipe.getWidth()) * SLOT_SIZE;

            builder.addInputSlot(x, y)
                    .addIngredients(VanillaTypes.ITEM_STACK, ingredients);
        }

        List<ItemStack> outputs = nonEmpty(recipe.getOutputs());
        if (!outputs.isEmpty()) {
            builder.addOutputSlot(OUTPUT_X, OUTPUT_Y)
                    .addIngredients(VanillaTypes.ITEM_STACK, outputs);
        }
    }

    @Override
    public void draw(
            IMultiFenceRecipeWrapper recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        List<List<ItemStack>> inputs = recipe.getInputs();

        for (int index = 0; index < inputs.size(); index++) {
            if (nonEmpty(inputs.get(index)).isEmpty()) {
                continue;
            }

            int x = INPUT_X + (index % recipe.getWidth()) * SLOT_SIZE;
            int y = INPUT_Y + (index / recipe.getWidth()) * SLOT_SIZE;
            slot.draw(guiGraphics, x, y);
        }

        if (!nonEmpty(recipe.getOutputs()).isEmpty()) {
            slot.draw(guiGraphics, OUTPUT_X, OUTPUT_Y);
        }
    }

    private static List<ItemStack> nonEmpty(List<ItemStack> stacks) {
        List<ItemStack> result = new ArrayList<>();
        for (ItemStack stack : stacks) {
            if (stack != null && !stack.isEmpty()) {
                result.add(stack);
            }
        }
        return result;
    }
}
