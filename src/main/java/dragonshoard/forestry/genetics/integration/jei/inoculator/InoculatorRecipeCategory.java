
package dragonshoard.forestry.genetics.integration.jei.inoculator;

import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.genetics.Gene;
import dragonshoard.forestry.genetics.integration.jei.GeneticsJeiPlugin;
import dragonshoard.forestry.genetics.item.ItemSerum;
import dragonshoard.forestry.genetics.machine.inoculator.InoculatorLogic;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;

import java.util.Optional;

public class InoculatorRecipeCategory implements IRecipeCategory<InoculatorRecipeWrapper> {

    public static final RecipeType<InoculatorRecipeWrapper> RECIPE_TYPE =
            RecipeType.create("forestry", "inoculation", InoculatorRecipeWrapper.class);

    private final IDrawableAnimated arrowAnimated;
    private final boolean splicer;

    public InoculatorRecipeCategory() {
        this(false);
    }

    protected InoculatorRecipeCategory(boolean splicer) {
        this.arrowAnimated = GeneticsJeiPlugin.drawables.createArrowAnimated(56);
        this.splicer = splicer;
    }

    @Override
    public RecipeType<InoculatorRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Inoculation");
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
            InoculatorRecipeWrapper recipe,
            IFocusGroup focuses
    ) {
        ItemStack serum = recipe.getInputSerum();
        ItemStack target = recipe.getWildcardTarget();
        ItemStack output = target.copy();

        Optional<IFocus<ItemStack>> focusOptional =
                focuses.getFocuses(VanillaTypes.ITEM_STACK).findFirst();

        if (focusOptional.isPresent()) {
            IFocus<ItemStack> focus = focusOptional.get();
            ItemStack focusStack = focus.getTypedValue().getIngredient();

            if (AlleleManager.alleleRegistry.isIndividual(focusStack)) {
                if (focus.getRole() == RecipeIngredientRole.INPUT) {
                    serum = recipe.getInputSerum();
                    target = focusStack.copy();
                    output = InoculatorLogic.applySerum(target, serum);
                } else if (focus.getRole() == RecipeIngredientRole.OUTPUT) {
                    IIndividual individual =
                            AlleleManager.alleleRegistry.getIndividual(focusStack);

                    if (individual != null) {
                        ISpeciesRoot speciesRoot =
                                individual.getGenome().getSpeciesRoot();
                        IAlleleSpecies species =
                                individual.getGenome().getPrimary();

                        serum = ItemSerum.create(new Gene(
                                species,
                                speciesRoot.getSpeciesChromosomeType(),
                                speciesRoot
                        ));
                        serum.setDamageValue(0);

                        target = recipe.getWildcardTarget();
                        output = focusStack.copy();
                    }
                }
            } else if (focusStack.getItem() instanceof ItemSerum) {
                serum = focusStack.copy();
                target = recipe.getWildcardTarget();
                output = InoculatorLogic.applySerum(target, serum);
            }
        }

        if (!splicer) {
            FluidStack bacteriaVector = recipe.getBacteriaVector();

            builder.addInputSlot(1, 1)
                    .setFluidRenderer(
                            FluidType.BUCKET_VOLUME,
                            false,
                            16,
                            58
                    )
                    .addIngredient(ForgeTypes.FLUID_STACK, bacteriaVector);
        }

        builder.addInputSlot(22, 0)
                .addIngredient(VanillaTypes.ITEM_STACK, serum);

        builder.addInputSlot(42, 21)
                .addIngredient(VanillaTypes.ITEM_STACK, target);

        builder.addOutputSlot(92, 21)
                .addIngredient(VanillaTypes.ITEM_STACK, output);
    }

    @Override
    public void draw(
            InoculatorRecipeWrapper recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        IDrawable arrow = GeneticsJeiPlugin.drawables.getArrow();
        arrow.draw(guiGraphics, 69, 25);
        arrowAnimated.draw(guiGraphics, 69, 25);

        Minecraft minecraft = Minecraft.getInstance();

        String powerText = recipe.getPower() + " RF";
        int powerX = 15 + (130 - minecraft.font.width(powerText)) / 2;

        guiGraphics.drawString(
                minecraft.font,
                powerText,
                powerX,
                5,
                0x808080
        );

        String timeText = formatDuration(recipe.getProcessTicks());
        int timeX = 15 + (130 - minecraft.font.width(timeText)) / 2;

        guiGraphics.drawString(
                minecraft.font,
                timeText,
                timeX,
                45,
                0x808080
        );
    }

    private static String formatDuration(int processTicks) {
        int totalSeconds = Math.max(0, processTicks) / 20;

        if (totalSeconds < 60) {
            return totalSeconds + (totalSeconds == 1 ? " second" : " seconds");
        }

        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

        if (seconds == 0) {
            return minutes + (minutes == 1 ? " minute" : " minutes");
        }

        return minutes + "m " + seconds + "s";
    }
}
