
package buildcraft.lib.gui;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public class GuiStack implements ISimpleDrawable {

    private final ItemStack stack;

    public GuiStack(ItemStack stack) {
        this.stack = stack;
    }

    @Override
    public void drawAt(double x, double y) {
        Minecraft minecraft = Minecraft.getInstance();

        GuiGraphics graphics = new GuiGraphics(
                minecraft,
                new PoseStack(),
                minecraft.renderBuffers().bufferSource()
        );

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
