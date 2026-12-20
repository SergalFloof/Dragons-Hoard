package dragonshoard.arboretum.arboriculture.charcoal.jei;

import dragonshoard.arboretum.api.arboriculture.ICharcoalPileWall;
import dragonshoard.arboretum.core.ModuleCore;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.recipes.jei.ForestryRecipeCategory;
import dragonshoard.arboretum.registration.BlockRegistration;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class CharcoalPileWallCategory
        extends ForestryRecipeCategory<ICharcoalPileWall> {

    private final IDrawable flame;
    private final IDrawable arrow;
    private final IDrawableAnimated arrowAnimated;
    private final IDrawable flameAnimated;
    private final IDrawable slot;
    private final IDrawable icon;

    public CharcoalPileWallCategory(IGuiHelper helper) {
        super(
                helper.createBlankDrawable(120, 38),
                "for.jei.charcoal.pile.name"
        );

        ResourceLocation texture = new ResourceLocation(
                Constants.MOD_ID,
                "textures/gui/jei/recipes.png"
        );

        flame = helper.createDrawable(texture, 0, 0, 14, 14);
        IDrawableStatic flameFrame =
                helper.createDrawable(texture, 14, 0, 14, 14);
        flameAnimated = helper.createAnimatedDrawable(
                flameFrame,
                260,
                IDrawableAnimated.StartDirection.TOP,
                true
        );

        arrow = helper.createDrawable(texture, 0, 14, 22, 16);
        IDrawableStatic arrowFrame =
                helper.createDrawable(texture, 22, 14, 22, 16);
        arrowAnimated = helper.createAnimatedDrawable(
                arrowFrame,
                160,
                IDrawableAnimated.StartDirection.LEFT,
                false
        );

        slot = helper.getSlotDrawable();
        icon = helper.createDrawableIngredient(
                VanillaTypes.ITEM_STACK,
                new ItemStack(BlockRegistration.WOOD_PILE.get())
        );
    }

    @Override
    public mezz.jei.api.recipe.RecipeType<ICharcoalPileWall> getRecipeType() {
        return CharcoalJeiRecipeType.RECIPE_TYPE;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            ICharcoalPileWall recipe,
            IFocusGroup focuses) {
        builder.addInputSlot(0, 16)
                .addItemStacks(recipe.getDisplayItems());

        builder.addInputSlot(20, 16)
                .addItemStack(new ItemStack(BlockRegistration.WOOD_PILE.get()));

        builder.addOutputSlot(84, 16)
                .addItemStack(new ItemStack(
                        Items.CHARCOAL,
                        9 + recipe.getCharcoalAmount()
                ))
                .addRichTooltipCallback((slotView, tooltip) ->
                        tooltip.add(Component.translatable("for.jei.fortune")
                                .withStyle(ChatFormatting.GRAY)));

        int ashAmount = (9 + recipe.getCharcoalAmount()) / 4;
        if (ashAmount > 0) {
            builder.addOutputSlot(104, 16)
                    .addItemStack(new ItemStack(
                            ModuleCore.getItems().ash,
                            ashAmount
                    ))
                    .addRichTooltipCallback((slotView, tooltip) ->
                            tooltip.add(Component.translatable("for.jei.fortune")
                                    .withStyle(ChatFormatting.GRAY)));
        }
    }

    @Override
    public void draw(
            ICharcoalPileWall recipe,
            mezz.jei.api.gui.ingredient.IRecipeSlotsView recipeSlotsView,
            net.minecraft.client.gui.GuiGraphics guiGraphics,
            double mouseX,
            double mouseY) {
        flame.draw(guiGraphics, 52, 0);
        flameAnimated.draw(guiGraphics, 52, 0);
        arrow.draw(guiGraphics, 50, 16);
        arrowAnimated.draw(guiGraphics, 50, 16);
        slot.draw(guiGraphics, 0, 16);
        slot.draw(guiGraphics, 20, 16);
        slot.draw(guiGraphics, 84, 16);
        slot.draw(guiGraphics, 104, 16);
    }
}
