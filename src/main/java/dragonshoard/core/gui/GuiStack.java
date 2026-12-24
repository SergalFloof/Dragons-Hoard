package dragonshoard.core.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

public class GuiStack implements ISimpleDrawable {

    private final ItemStack stack;

    public GuiStack(ItemStack stack) {
        this.stack = stack;
    }

    @Override
    public void drawAt(double x, double y) {
        throw new UnsupportedOperationException(
                "GuiStack requires the active GuiGraphics context"
        );
    }

    @Override
    public void drawAt(GuiGraphics graphics, double x, double y) {
        Minecraft minecraft = Minecraft.getInstance();

        int drawX = (int) x;
        int drawY = (int) y;

        graphics.renderItem(stack, drawX, drawY);
        graphics.renderItemDecorations(
                minecraft.font,
                stack,
                drawX,
                drawY
        );
    }
}