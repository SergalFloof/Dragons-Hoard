
package dragonshoard.forestry.genetics.integration.jei.database;

import dragonshoard.forestry.genetics.integration.jei.GeneticsJeiPlugin;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;

import net.minecraft.network.chat.Component;

import java.awt.Color;

public class DatabaseRecipeCategory implements IRecipeCategory<DatabaseRecipeWrapper> {

    public static final RecipeType<DatabaseRecipeWrapper> RECIPE_TYPE =
            RecipeType.create("genetics", "database", DatabaseRecipeWrapper.class);

    private final IDrawable background;
    private final IDrawableAnimated arrowAnimated;

    public DatabaseRecipeCategory() {
        this.background = GeneticsJeiPlugin.guiHelper.createBlankDrawable(140, 75);
        this.arrowAnimated = GeneticsJeiPlugin.drawables.createArrowAnimated(20);
    }

    @Override
    public RecipeType<DatabaseRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Genetic Database");
    }

    @Override
    public IDrawable getBackground() {
        return this.background;
    }

    @Override
    public IDrawable getIcon() {
        return null;
    }

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            DatabaseRecipeWrapper recipe,
            IFocusGroup focuses
    ) {
        builder.addInputSlot(30, 0)
                .addIngredient(VanillaTypes.ITEM_STACK, recipe.getInput());

        builder.addInputSlot(58, 18)
                .addItemStack(recipe.getDatabase());

        builder.addOutputSlot(85, 0)
                .addItemStacks(recipe.getOutputs());
    }

    @Override
    public void draw(
            mezz.jei.api.gui.drawable.IDrawableAnimated ignored,
            net.minecraft.client.gui.GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        this.arrowAnimated.draw(guiGraphics, 60, 4);

        guiGraphics.drawWordWrap(
                net.minecraft.client.Minecraft.getInstance().font,
                Component.literal(
                        "Open the database and pick up an empty serum. Click the serum on a Sequenced gene to apply."
                ),
                0,
                40,
                140,
                Color.GRAY.getRGB()
        );
    }
}
