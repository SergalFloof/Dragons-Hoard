
package dragonshoard.binnie.extratrees.integration.jei.distillery;

import dragonshoard.binnie.extratrees.core.ExtraTreeTexture;
import dragonshoard.binnie.extratrees.integration.jei.ExtraTreesJeiPlugin;
import dragonshoard.binnie.extratrees.machines.distillery.DistilleryLogic;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidType;

public class DistilleryRecipeCategory implements IRecipeCategory<DistilleryRecipeWrapper> {

    public static final RecipeType<DistilleryRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(
                    "extratrees",
                    "distilling",
                    DistilleryRecipeWrapper.class
            );

    private final IDrawable background;
    private final IDrawable distilleryBase;
    private final IDrawable outputIndicator;
    private final IDrawableAnimated liquidFlow;

    public DistilleryRecipeCategory() {
        ResourceLocation texture =
                ExtraTreeTexture.GUI.getTexture().getResourceLocation();

        this.background =
                ExtraTreesJeiPlugin.guiHelper.createBlankDrawable(84, 60);

        this.distilleryBase =
                ExtraTreesJeiPlugin.guiHelper.createDrawable(
                        texture,
                        43, 0, 58, 60
                );

        IDrawableStatic flowDrawable =
                ExtraTreesJeiPlugin.guiHelper.createDrawable(
                        texture,
                        101, 0, 38, 60
                );

        this.liquidFlow =
                ExtraTreesJeiPlugin.guiHelper.createAnimatedDrawable(
                        flowDrawable,
                        200,
                        IDrawableAnimated.StartDirection.LEFT,
                        false
                );

        this.outputIndicator =
                ExtraTreesJeiPlugin.guiHelper.createDrawable(
                        texture,
                        68, 66, 17, 7
                );
    }

    @Override
    public RecipeType<DistilleryRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Distilling");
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
            DistilleryRecipeWrapper recipe,
            IFocusGroup focuses
    ) {
        builder.addInputSlot(1, 1)
                .setFluidRenderer(
                        DistilleryLogic.INPUT_FLUID_AMOUNT,
                        false,
                        16,
                        58
                )
                .addIngredient(
                        ForgeTypes.FLUID_STACK,
                        recipe.getInput()
                );

        builder.addOutputSlot(65, 1)
                .setFluidRenderer(
                        DistilleryLogic.INPUT_FLUID_AMOUNT,
                        false,
                        16,
                        58
                )
                .addIngredient(
                        ForgeTypes.FLUID_STACK,
                        recipe.getOutput()
                );
    }

    @Override
    public void draw(
            DistilleryRecipeWrapper recipe,
            mezz.jei.api.gui.ingredient.IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        distilleryBase.draw(guiGraphics, 0, 0);
        liquidFlow.draw(guiGraphics, 18, 0);

        outputIndicator.draw(
                guiGraphics,
                47,
                14 + recipe.getLevel() * 15
        );
    }
}
