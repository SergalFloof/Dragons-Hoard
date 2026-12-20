
package dragonshoard.arboretum.book.gui.buttons;

import javax.annotation.Nullable;

import dragonshoard.arboretum.book.gui.GuiForesterBook;
import dragonshoard.arboretum.core.gui.tooltips.IToolTipProvider;
import dragonshoard.arboretum.core.gui.tooltips.ToolTip;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class GuiButtonBack extends AbstractWidget implements IToolTipProvider {

	private Runnable onPress = () -> {
	};

	public GuiButtonBack(int buttonId, int x, int y) {
	    super(x, y, 18, 9, Component.empty());
	}

    @Override
    protected void renderWidget(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick) {

        graphics.blit(
                GuiForesterBook.TEXTURE,
                getX(),
                getY(),
                isHoveredOrFocused() ? 54 : 36,
                181,
                18,
                9
        );
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        onPress.run();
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
        return mouseX >= getX()
                && mouseY >= getY()
                && mouseX < getX() + width
                && mouseY < getY() + height;
    }

    @Override
    protected void updateWidgetNarration(
            NarrationElementOutput narrationElementOutput) {
        defaultButtonNarrationText(narrationElementOutput);
    }
    
    public void setOnPress(Runnable onPress) {
        this.onPress = onPress;
    }
}
