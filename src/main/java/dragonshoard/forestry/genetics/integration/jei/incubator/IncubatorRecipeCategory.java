
package dragonshoard.forestry.genetics.integration.jei.incubator;

import dragonshoard.forestry.genetics.integration.jei.GeneticsJeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class IncubatorRecipeCategory implements IRecipeCategory<IncubatorRecipeWrapper> {

    public static final RecipeType<IncubatorRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(
                    "forestry",
                    "incubation",
                    IncubatorRecipeWrapper.class
            );

    private final IDrawable background;
    private final IDrawable tank;
    private final IDrawable tankOverlay;
    private final IDrawableAnimated arrowAnimated;
    private final IDrawable arrow;
    private final IDrawable slot;

    public IncubatorRecipeCategory() {
        this.background =
                GeneticsJeiPlugin.guiHelper.createBlankDrawable(112, 60);

        this.tank = GeneticsJeiPlugin.drawables.getTank();
        this.tankOverlay = GeneticsJeiPlugin.drawables.getTankOverlay();

        this.arrow = GeneticsJeiPlugin.drawables.getArrow();
        this.arrowAnimated =
                GeneticsJeiPlugin.drawables.createArrowAnimated(56);

        this.slot = GeneticsJeiPlugin.guiHelper.getSlotDrawable();
    }

    @Override
    public RecipeType<IncubatorRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Incubation");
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
            IncubatorRecipeWrapper recipe,
            IFocusGroup focuses
    ) {
        // Fluid input
        builder.addInputSlot(1, 1)
                .setFluidRenderer(
                        50,
                        false,
                        16,
                        58
                )
                .addIngredient(
                        ForgeTypes.FLUID_STACK,
                        recipe.getFluidInput()
                );

        // Fluid output, if this recipe produces one
        if (recipe.getFluidOutput() != null) {
            builder.addOutputSlot(95, 1)
                    .setFluidRenderer(
                            50,
                            false,
                            16,
                            58
                    )
                    .addIngredient(
                            ForgeTypes.FLUID_STACK,
                            recipe.getFluidOutput()
                    );
        }

        // Item input
        builder.addInputSlot(22, 22)
                .setBackground(slot, 0, 0)
                .addIngredient(
                        VanillaTypes.ITEM_STACK,
                        recipe.getItemInput()
                );

        // Item output
        if (!recipe.getItemOutput().isEmpty()) {
            builder.addOutputSlot(72, 22)
                    .setBackground(slot, 0, 0)
                    .addIngredient(
                            VanillaTypes.ITEM_STACK,
                            recipe.getItemOutput()
                    );
        }
    }

    @Override
    public void draw(
            IncubatorRecipeWrapper recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        // Fluid tank backgrounds and overlays
        tank.draw(guiGraphics, 1, 1);
        tankOverlay.draw(guiGraphics, 1, 1);

        tank.draw(guiGraphics, 95, 1);
        tankOverlay.draw(guiGraphics, 95, 1);

        // Processing arrow
        arrow.draw(guiGraphics, 49, 26);
        arrowAnimated.draw(guiGraphics, 49, 26);

        // Loss chance information
        float loss = recipe.getLossChance();

        if (loss > 0) {
            guiGraphics.drawString(
                    Minecraft.getInstance().font,
                    "Item",
                    24,
                    0,
                    0xFF808080
            );

            String lossString = String.format(
                    "Loss: %.0f%%",
                    loss * 100
            );

            guiGraphics.drawString(
                    Minecraft.getInstance().font,
                    lossString,
                    24,
                    10,
                    0xFF808080
            );
        }
    }
}
