package dragonshoard.arboretum.book.gui.buttons;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

import javax.annotation.Nullable;

import dragonshoard.arboretum.book.gui.GuiForesterBook;
import dragonshoard.arboretum.core.gui.tooltips.IToolTipProvider;
import dragonshoard.arboretum.core.gui.tooltips.ToolTip;

public class GuiButtonPage extends AbstractWidget implements IToolTipProvider {
    public boolean left;

    public GuiButtonPage(int buttonId, int x, int y, boolean left) {
        super(x, y, 18, 10, Component.empty());
        this.left = left;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blit(
            GuiForesterBook.TEXTURE,
            getX(),
            getY(),
            isHoveredOrFocused() ? 18 : 0,
            181 + (left ? 10 : 0),
            18,
            10
        );
    }

    @Nullable
    @Override
    public ToolTip getToolTip(int mouseX, int mouseY) {
        return null;
    }

    @Override
    public boolean isToolTipVisible() {
        return false;
    }

    @Override
    public boolean isMouseOver(int mouseX, int mouseY) {
        return false;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        defaultButtonNarrationText(narrationElementOutput);
    }
    
    private Runnable onPress = () -> {
    };

    public void setOnPress(Runnable onPress) {
        this.onPress = onPress;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        onPress.run();
    }
}