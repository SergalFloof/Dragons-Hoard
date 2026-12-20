
package dragonshoard.arboretum.core.gui;

import java.util.Collection;
import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.gui.tooltips.IToolTipProvider;
import dragonshoard.arboretum.core.gui.tooltips.ToolTip;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class GuiUtil {

    public static void drawItemStack(
            GuiGraphics graphics,
            GuiForestry<?> gui,
            ItemStack stack,
            int xPos,
            int yPos) {
        drawItemStack(graphics, stack, xPos, yPos);
    }

    public static void drawItemStack(
            GuiGraphics graphics,
            ItemStack stack,
            int xPos,
            int yPos) {
        if (stack.isEmpty()) {
            return;
        }

        graphics.renderItem(stack, xPos, yPos);
        graphics.renderItemDecorations(
                Minecraft.getInstance().font,
                stack,
                xPos,
                yPos);
    }

    public static void drawToolTips(
            GuiGraphics graphics,
            IGuiSizable gui,
            @Nullable IToolTipProvider provider,
            ToolTip toolTips,
            int mouseX,
            int mouseY) {
        List<String> lines = toolTips.getLines();

        if (lines.isEmpty()) {
            return;
        }

        int offsetX = 0;
        int offsetY = 0;

        if (provider == null || provider.isRelativeToGui()) {
            offsetX = -gui.getGuiLeft();
            offsetY = -gui.getGuiTop();
        }

        graphics.pose().pushPose();
        graphics.pose().translate(offsetX, offsetY, 0.0F);

        List<Component> components = lines.stream()
                .map(line -> (Component) Component.literal(line))
                .toList();

        graphics.renderComponentTooltip(
                Minecraft.getInstance().font,
                components,
                mouseX,
                mouseY);

        graphics.pose().popPose();
    }

    public static void drawToolTips(
            GuiGraphics graphics,
            IGuiSizable gui,
            Collection<?> objects,
            int mouseX,
            int mouseY) {
        for (Object obj : objects) {
            if (!(obj instanceof IToolTipProvider provider)) {
                continue;
            }

            if (!provider.isToolTipVisible()) {
                continue;
            }

            int mX = mouseX;
            int mY = mouseY;

            if (provider.isRelativeToGui()) {
                mX -= gui.getGuiLeft();
                mY -= gui.getGuiTop();
            }

            ToolTip tips = provider.getToolTip(mX, mY);

            if (tips == null) {
                continue;
            }

            boolean mouseOver = provider.isMouseOver(mX, mY);
            tips.onTick(mouseOver);

            if (mouseOver && tips.isReady()) {
                tips.refresh();
                drawToolTips(
                        graphics,
                        gui,
                        provider,
                        tips,
                        mouseX,
                        mouseY);
            }
        }
    }
}
