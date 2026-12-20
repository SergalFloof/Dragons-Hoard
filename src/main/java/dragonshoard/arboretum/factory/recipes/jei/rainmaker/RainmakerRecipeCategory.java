package dragonshoard.arboretum.factory.recipes.jei.rainmaker;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.recipes.jei.ForestryRecipeCategory;
import dragonshoard.arboretum.factory.ModuleFactory;
import dragonshoard.arboretum.registration.BlockRegistration;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class RainmakerRecipeCategory
        extends ForestryRecipeCategory<RainmakerRecipeWrapper> {

    public static final RecipeType<RainmakerRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(
            		Constants.MOD_ID,
                    "rainmaker",
                    RainmakerRecipeWrapper.class
            );

    private final IDrawable slot;
    private final IDrawable icon;

    public RainmakerRecipeCategory(IGuiHelper guiHelper) {
        super(guiHelper.createBlankDrawable(150, 30), "block.dragonshoard.forestry.rainmaker");
        slot = guiHelper.getSlotDrawable();
        icon = guiHelper.createDrawableItemStack(
                new ItemStack(BlockRegistration.RAINMAKER.get())
        );
    }

    @Override
    public RecipeType<RainmakerRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            RainmakerRecipeWrapper recipe,
            IFocusGroup focuses) {
        builder.addInputSlot(0, 0)
                .addItemStack(recipe.getSubstrate().getItem());
    }

    @Override
    public void draw(
            RainmakerRecipeWrapper recipe,
            mezz.jei.api.gui.ingredient.IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY) {
        slot.draw(guiGraphics, 0, 0);

        var substrate = recipe.getSubstrate();
        Component effect = Component.translatable(
                substrate.isReverse()
                        ? "for.jei.rainmaker.stops.rain"
                        : "for.jei.rainmaker.causes.rain"
        );
        Component speed = Component.translatable(
                "for.jei.rainmaker.speed",
                substrate.getSpeed()
        );

        var font = Minecraft.getInstance().font;
        guiGraphics.drawString(
                font,
                effect,
                24,
                0,
                0x404040,
                false
        );
        guiGraphics.drawString(
                font,
                speed,
                24,
                10,
                0x808080,
                false
        );

        if (!substrate.isReverse()) {
            Component duration = Component.translatable(
                    "for.jei.rainmaker.duration",
                    substrate.getDuration()
            );
            guiGraphics.drawString(
                    font,
                    duration,
                    24,
                    20,
                    0x808080,
                    false
            );
        }
    }
}
