
package dragonshoard.forestry.genetics.integration.jei.polymeriser;

import dragonshoard.forestry.genetics.integration.jei.GeneticsJeiPlugin;
import dragonshoard.forestry.genetics.machine.polymeriser.Polymeriser;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;

public class PolymeriserRecipeCategory implements IRecipeCategory<PolymeriserRecipeWrapper> {

    public static final RecipeType<PolymeriserRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(
                    "forestry",
                    "polymeriser",
                    PolymeriserRecipeWrapper.class
            );

    private final IDrawableAnimated arrowAnimated;

    public PolymeriserRecipeCategory() {
        this.arrowAnimated =
                GeneticsJeiPlugin.drawables.createArrowAnimated(56);
    }

    @Override
    public RecipeType<PolymeriserRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Polymerisation");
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
            PolymeriserRecipeWrapper recipe,
            mezz.jei.api.recipe.IFocusGroup focuses
    ) {
        IDrawable slot = GeneticsJeiPlugin.guiHelper.getSlotDrawable();

        builder.addInputSlot(42, 21)
                .setBackground(slot, -1, -1)
                .addIngredient(VanillaTypes.ITEM_STACK, recipe.getInput());

        builder.addInputSlot(42, 42)
                .setBackground(slot, -1, -1)
                .addIngredient(
                        VanillaTypes.ITEM_STACK,
                        new ItemStack(Items.GOLD_NUGGET)
                )
                .addTooltipCallback((slotView, tooltip) ->
                        tooltip.add(Component.literal("5x Processing Speed"))
                );

        builder.addOutputSlot(92, 21)
                .setBackground(slot, -1, -1)
                .addIngredient(VanillaTypes.ITEM_STACK, recipe.getOutput());

        addFluidSlot(
                builder,
                Polymeriser.TANK_BACTERIA,
                1,
                recipe.getBacteria()
        );

        addFluidSlot(
                builder,
                Polymeriser.TANK_DNA,
                21,
                recipe.getDNA()
        );
    }

    private void addFluidSlot(
            IRecipeLayoutBuilder builder,
            int tank,
            int x,
            FluidStack fluid
    ) {
        builder.addInputSlot(x, 1)
                .setFluidRenderer(
                        FluidType.BUCKET_VOLUME,
                        false,
                        16,
                        58
                )
                .addIngredient(
                        mezz.jei.api.forge.ForgeTypes.FLUID_STACK,
                        fluid
                );
    }

    @Override
    public void draw(
            PolymeriserRecipeWrapper recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        IDrawable arrow = GeneticsJeiPlugin.drawables.getArrow();
        arrow.draw(guiGraphics, 69, 25);
        arrowAnimated.draw(guiGraphics, 69, 25);
    }
}
