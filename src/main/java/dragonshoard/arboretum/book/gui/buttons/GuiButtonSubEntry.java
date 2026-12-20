package dragonshoard.arboretum.book.gui.buttons;

import java.util.Collections;
import java.util.List;

import dragonshoard.arboretum.api.book.IBookEntry;
import dragonshoard.arboretum.book.gui.GuiForesterBook;
import dragonshoard.arboretum.core.gui.GuiUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class GuiButtonSubEntry extends AbstractWidget {
    public final IBookEntry selectedEntry;
    public final IBookEntry subEntry;

    public GuiButtonSubEntry(int buttonId, int x, int y, IBookEntry subEntry, IBookEntry selectedEntry) {
        super(x, y, 24, 21, Component.empty());
        this.subEntry = subEntry;
        this.selectedEntry = selectedEntry;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean active = subEntry == selectedEntry;

        graphics.blit(
            GuiForesterBook.TEXTURE,
            getX(),
            getY(),
            48 + (active ? 24 : 0),
            201,
            24,
            21
        );

        graphics.pose().pushPose();
        graphics.pose().translate(getX() + 8.0F, getY() + 4.0F, 0.0F);
        graphics.pose().scale(0.85F, 0.85F, 1.0F);

        GuiUtil.drawItemStack(graphics, subEntry.getStack(), 0, 0);

        graphics.pose().popPose();
    }

    public List<String> getToolTip() {
        return Collections.singletonList(subEntry.getTitle());
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= getX()
                && mouseY >= getY()
                && mouseX < getX() + width
                && mouseY < getY() + height;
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