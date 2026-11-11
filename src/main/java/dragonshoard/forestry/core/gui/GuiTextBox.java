
package dragonshoard.forestry.core.gui;

import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

public class GuiTextBox extends EditBox {
    private static final int ENABLED_COLOR = 14737632;
    private static final int DISABLED_COLOR = 7368816;

    private final Font font;
    private final int startX;
    private final int startY;
    private final int boxWidth;
    private final int boxHeight;

    private int lineScroll;
    private int maxLines;

    public GuiTextBox(
            int id,
            Font font,
            int startX,
            int startY,
            int width,
            int height
    ) {
        super(font, startX, startY, width, height, Component.empty());

        this.font = font;
        this.startX = startX;
        this.startY = startY;
        this.boxWidth = width;
        this.boxHeight = height;

        setBordered(false);
    }

    public void advanceLine() {
        if (lineScroll < maxLines - 1) {
            lineScroll++;
        }
    }

    public void regressLine() {
        if (lineScroll > 0) {
            lineScroll--;
        }
    }

    public boolean moreLinesAllowed() {
        return getLines(getCursoredText()).size() * font.lineHeight
                < boxHeight;
    }

    private String getCursoredText() {
        if (!isFocused()) {
            return getValue();
        }

        int cursorPos = getCursorPosition();
        String text = getValue();

        if (cursorPos < 0) {
            return text;
        }

        if (cursorPos >= text.length()) {
            return text + "_";
        }

        return text.substring(0, cursorPos)
                + "_"
                + text.substring(cursorPos);
    }

    private List<FormattedCharSequence> getLines(String text) {
        return font.split(
                Component.literal(text),
                Math.max(1, boxWidth - 4)
        );
    }

    @Override
    public void renderWidget(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        if (!visible) {
            return;
        }


        int textColor = isFocused() ? ENABLED_COLOR : DISABLED_COLOR;

        drawScrolledSplitString(
                graphics,
                getCursoredText(),
                startX + 2,
                startY + 2,
                textColor
        );
    }

    private void drawScrolledSplitString(
            GuiGraphics graphics,
            String text,
            int x,
            int y,
            int textColor
    ) {
        List<FormattedCharSequence> lines = getLines(text);
        maxLines = lines.size();

        int lineY = y;
        int visibleLine = 0;

        for (int i = lineScroll; i < lines.size(); i++) {
            if (lineY + font.lineHeight - y > boxHeight) {
                break;
            }

            graphics.drawString(
                    font,
                    lines.get(i),
                    x,
                    lineY,
                    textColor,
                    false
            );

            lineY += font.lineHeight;
            visibleLine++;
        }

        if (maxLines == 0) {
            lineScroll = 0;
        } else if (lineScroll >= maxLines) {
            lineScroll = maxLines - 1;
        }
    }

    /**
     * Draws the multiline text box using the supplied GUI graphics context.
     */
    public void drawTextBox(GuiGraphics graphics) {
        renderWidget(graphics, 0, 0, 0.0F);
    }
}
