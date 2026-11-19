package dragonshoard.forestry.factory.recipes.jei.centrifuge;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.recipes.jei.ForestryRecipeCategory;
import dragonshoard.forestry.factory.ModuleFactory;
import dragonshoard.forestry.registration.BlockRegistration;
import mezz.jei.api.constants.VanillaTypes;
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

public class CentrifugeRecipeCategory
        extends ForestryRecipeCategory<CentrifugeRecipeWrapper> {

    public static final RecipeType<CentrifugeRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(
                    "forestry",
                    "centrifuge",
                    CentrifugeRecipeWrapper.class
            );

    private static final int[][] OUTPUT_POSITIONS = {
            {100, 0}, {118, 0}, {136, 0},
            {100, 18}, {118, 18}, {136, 18},
            {100, 36}, {118, 36}, {136, 36}
    };

    private final IDrawableAnimated arrow;
    private final IDrawable icon;

    public CentrifugeRecipeCategory(IGuiHelper guiHelper) {
        super(
                guiHelper.createDrawable(
                        new ResourceLocation(
                                Constants.MOD_ID,
                                "textures/gui/centrifugesocket2.png"
                        ),
                        11, 18, 154, 54
                ),
                "block.dragonshoard.forestry.centrifuge"
        );

        IDrawableStatic arrowFrame = guiHelper.createDrawable(
                new ResourceLocation(
                        Constants.MOD_ID,
                        "textures/gui/centrifugesocket2.png"
                ),
                176, 0, 4, 17
        );

        arrow = guiHelper.createAnimatedDrawable(
                arrowFrame,
                80,
                IDrawableAnimated.StartDirection.BOTTOM,
                false
        );

        icon = guiHelper.createDrawableItemStack(
                new ItemStack(BlockRegistration.CENTRIFUGE.get())
        );
    }

    @Override
    public RecipeType<CentrifugeRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            CentrifugeRecipeWrapper wrapper,
            IFocusGroup focuses) {
        builder.addInputSlot(4, 18)
                .addItemStack(wrapper.getRecipe().getInput());

        List<Map.Entry<ItemStack, Float>> products =
                new ArrayList<>(wrapper.getRecipe().getAllProducts().entrySet());
        products.sort(Map.Entry.<ItemStack, Float>comparingByValue().reversed());

        NumberFormat percentFormat = NumberFormat.getPercentInstance();
        percentFormat.setMaximumFractionDigits(2);

        for (int i = 0; i < Math.min(products.size(), OUTPUT_POSITIONS.length); i++) {
            Map.Entry<ItemStack, Float> product = products.get(i);
            int[] position = OUTPUT_POSITIONS[i];
            String chance = percentFormat.format(
                    Math.max(0.0F, Math.min(1.0F, product.getValue()))
            );

            builder.addOutputSlot(position[0], position[1])
                    .addItemStack(product.getKey())
                    .addRichTooltipCallback((slotView, tooltip) ->
                            tooltip.add(Component.translatable(
                                    "for.jei.chance",
                                    chance
                            ).withStyle(ChatFormatting.GRAY)));
        }
    }

    @Override
    public void draw(
            CentrifugeRecipeWrapper recipe,
            mezz.jei.api.gui.ingredient.IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY) {
        arrow.draw(guiGraphics, 32, 18);
        arrow.draw(guiGraphics, 56, 18);
    }
}
