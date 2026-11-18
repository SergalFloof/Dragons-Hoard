package dragonshoard.forestry.farming.compat;

import java.awt.Color;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.recipes.jei.ForestryRecipeCategory;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class FarmingInfoRecipeCategory
        extends ForestryRecipeCategory<FarmingInfoRecipeWrapper> {

    public static final RecipeType<FarmingInfoRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(
                    "forestry",
                    "farming",
                    FarmingInfoRecipeWrapper.class
            );

    private final IDrawable slotDrawable;
    private final IDrawable addition;
    private final IDrawable arrow;
    private final IDrawable icon;

    public FarmingInfoRecipeCategory(IGuiHelper guiHelper) {
        super(guiHelper.createBlankDrawable(144, 90), "for.jei.farming.name");

        slotDrawable = guiHelper.getSlotDrawable();

        ResourceLocation texture = new ResourceLocation(
                Constants.MOD_ID,
                "textures/gui/jei/recipes.png"
        );

        addition = guiHelper.createDrawable(texture, 44, 0, 15, 15);
        arrow = guiHelper.createDrawable(texture, 59, 0, 15, 15);
        icon = guiHelper.createDrawableItemStack(
                dragonshoard.forestry.core.ModuleCore.getItems()
                        .circuitboards.get(
                                dragonshoard.forestry.core.circuits.EnumCircuitBoardType.INTRICATE,
                                1
                        )
        );
    }

    @Override
    public RecipeType<FarmingInfoRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            FarmingInfoRecipeWrapper recipe,
            IFocusGroup focuses) {
        builder.addInputSlot(63, 18)
                .addItemStack(recipe.getTube());

        for (int i = 0; i < 4; i++) {
            int x = (i % 2) * 18;
            int y = 54 + (i / 2) * 18;

            builder.addInputSlot(x, y)
                    .addItemStacks(recipe.getSoilGroups().get(i));

            builder.addInputSlot(54 + x, y)
                    .addItemStacks(recipe.getGermlingGroups().get(i));

            builder.addOutputSlot(108 + x, y)
                    .addItemStacks(recipe.getProductGroups().get(i));
        }
    }

    @Override
    public void draw(
            FarmingInfoRecipeWrapper recipe,
            mezz.jei.api.gui.ingredient.IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY) {
        slotDrawable.draw(guiGraphics, 63, 18);

        for (int x = 0; x < 2; x++) {
            for (int y = 0; y < 2; y++) {
                slotDrawable.draw(guiGraphics, x * 18, 54 + y * 18);
                slotDrawable.draw(guiGraphics, 54 + x * 18, 54 + y * 18);
                slotDrawable.draw(guiGraphics, 108 + x * 18, 54 + y * 18);
            }
        }

        addition.draw(guiGraphics, 37, 64);
        arrow.draw(guiGraphics, 91, 64);

        var font = Minecraft.getInstance().font;
        String circuitName = Component.translatable(
                recipe.getCircuit().getUnlocalizedName()
        ).getString();
        guiGraphics.drawString(
                font,
                circuitName,
                (144 - font.width(circuitName)) / 2,
                3,
                Color.DARK_GRAY.getRGB(),
                false
        );

        drawCentered(guiGraphics, Component.translatable("for.jei.farming.soil"), 18, 45);
        drawCentered(guiGraphics, Component.translatable("for.jei.farming.germlings"), 72, 45);
        drawCentered(guiGraphics, Component.translatable("for.jei.farming.products"), 126, 45);
    }

    private static void drawCentered(
            GuiGraphics guiGraphics,
            Component text,
            int centerX,
            int y) {
        var font = Minecraft.getInstance().font;
        guiGraphics.drawString(
                font,
                text,
                centerX - font.width(text) / 2,
                y,
                Color.DARK_GRAY.getRGB(),
                false
        );
    }
}
