package dragonshoard.arboretum.book.gui.buttons;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import dragonshoard.arboretum.api.book.IBookEntry;
import dragonshoard.arboretum.core.gui.GuiUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ItemStack;

public class GuiButtonEntry extends AbstractWidget {
    public final IBookEntry entry;
    
    private final Runnable onPress;

    public GuiButtonEntry(int x, int y, IBookEntry entry, Runnable onPress) {
        super(
                x,
                y,
                Minecraft.getInstance().font.width(entry.getTitle()) + 9,
                11,
                Component.literal(entry.getTitle())
        );

        this.entry = entry;
        this.onPress = onPress;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Component text = Component.literal(entry.getTitle())
                .withStyle(isHoveredOrFocused() ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY);

        graphics.drawString(
            Minecraft.getInstance().font,
            text,
            getX() + 9,
            getY(),
            0,
            false
        );

        ItemStack stack = entry.getStack();

        if (!stack.isEmpty()) {
            graphics.pose().pushPose();
            graphics.pose().translate(getX(), getY(), 0.0F);
            graphics.pose().scale(0.5F, 0.5F, 1.0F);

            GuiUtil.drawItemStack(graphics, stack, 0, 0);

            graphics.pose().popPose();
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        defaultButtonNarrationText(narrationElementOutput);
    }
}