
package dragonshoard.forestry.genetics.integration.jei.genepool;

import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.genetics.Genetics;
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
import net.minecraftforge.fluids.FluidType;

public class GenepoolRecipeCategory implements IRecipeCategory<GenepoolRecipeWrapper> {

    public static final RecipeType<GenepoolRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(
                    Genetics.instance.getModId(),
                    "genepool",
                    GenepoolRecipeWrapper.class
            );

    private final IDrawable background;
    private final IDrawable tank;
    private final IDrawable tankOverlay;
    private final IDrawableAnimated arrowAnimated;
    private final IDrawable arrow;

    public GenepoolRecipeCategory() {
        this.background =
                GeneticsJeiPlugin.guiHelper.createBlankDrawable(114, 60);

        this.tank = GeneticsJeiPlugin.drawables.getTank();
        this.tankOverlay = GeneticsJeiPlugin.drawables.getTankOverlay();

        this.arrow = GeneticsJeiPlugin.drawables.getArrow();
        this.arrowAnimated =
                GeneticsJeiPlugin.drawables.createArrowAnimated(56);
    }

    @Override
    public RecipeType<GenepoolRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal(
                Translator.translateToLocal(
                        "genetics.machine.lab_machine.genepool"
                )
        );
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
            GenepoolRecipeWrapper recipe,
            IFocusGroup focuses
    ) {
        // Enzyme input
        builder.addInputSlot(22, 0)
                .addIngredient(
                        VanillaTypes.ITEM_STACK,
                        recipe.getEnzyme()
                );

        // Individual input
        builder.addInputSlot(42, 41)
                .addIngredient(
                        VanillaTypes.ITEM_STACK,
                        recipe.getInput()
                );

        // Ethanol input tank
        builder.addInputSlot(1, 1)
                .setFluidRenderer(
                        FluidType.BUCKET_VOLUME,
                        false,
                        16,
                        58
                )
                .addIngredient(
                        ForgeTypes.FLUID_STACK,
                        recipe.getEthanolInput()
                );

        // DNA output tank
        builder.addOutputSlot(96, 1)
                .setFluidRenderer(
                        FluidType.BUCKET_VOLUME,
                        false,
                        16,
                        58
                )
                .addIngredient(
                        ForgeTypes.FLUID_STACK,
                        recipe.getDnaOutput()
                );
    }

    @Override
    public void draw(
            GenepoolRecipeWrapper recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        // Fluid tank backgrounds and overlays
        tank.draw(guiGraphics, 1, 1);
        tankOverlay.draw(guiGraphics, 1, 1);

        tank.draw(guiGraphics, 96, 1);
        tankOverlay.draw(guiGraphics, 96, 1);

        // Processing arrow
        arrow.draw(guiGraphics, 69, 45);
        arrowAnimated.draw(guiGraphics, 69, 45);

        // Enzyme usage
        String usedString = String.format(
                "%.2f",
                recipe.getUsedEnzyme()
        );

        guiGraphics.drawString(
                Minecraft.getInstance().font,
                usedString,
                22,
                20,
                0xFF808080
        );
    }
}
