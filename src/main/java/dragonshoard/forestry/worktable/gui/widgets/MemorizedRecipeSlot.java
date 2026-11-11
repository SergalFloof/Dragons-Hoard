
package dragonshoard.forestry.worktable.gui.widgets;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.core.gui.widgets.ItemStackWidgetBase;
import dragonshoard.forestry.core.gui.widgets.WidgetManager;
import dragonshoard.forestry.core.render.TextureManagerForestry;
import dragonshoard.forestry.core.utils.SoundUtil;
import dragonshoard.forestry.worktable.gui.ContainerWorktable;
import dragonshoard.forestry.worktable.recipes.RecipeMemory;

public class MemorizedRecipeSlot extends ItemStackWidgetBase {
    private static final TextureAtlasSprite lockIcon =
            TextureManagerForestry.getInstance().getDefault("slots/locked");

    private final RecipeMemory recipeMemory;
    private final int slotNumber;

    public MemorizedRecipeSlot(
            WidgetManager manager,
            int xPos,
            int yPos,
            RecipeMemory recipeMemory,
            int slot) {
        super(manager, xPos, yPos);
        this.recipeMemory = recipeMemory;
        this.slotNumber = slot;
    }

    @Override
    public ItemStack getItemStack() {
        return recipeMemory.getRecipeDisplayOutput(slotNumber);
    }

    @Override
    public void draw(GuiGraphics graphics, int startX, int startY) {
        super.draw(graphics, startX, startY);

        if (recipeMemory.isLocked(slotNumber)) {
            graphics.blit(
                    startX + xPos,
                    startY + yPos,
                    0,
                    16,
                    16,
                    lockIcon
            );
        }
    }

    @Override
    public void handleMouseClick(int mouseX, int mouseY, int mouseButton) {
        if (!getItemStack().isEmpty()) {
            ContainerWorktable.sendRecipeClick(mouseButton, slotNumber);
            SoundUtil.playButtonClick();
        }
    }
}
