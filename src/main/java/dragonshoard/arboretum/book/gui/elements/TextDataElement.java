package dragonshoard.arboretum.book.gui.elements;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.book.data.TextData;
import dragonshoard.arboretum.core.gui.elements.GuiElement;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TextDataElement extends GuiElement {

    private final List<TextData> textElements = new ArrayList<>();

    public TextDataElement(int xPos, int yPos, int width, int height) {
        super(xPos, yPos, width, height);
    }

    @Override
    public int getHeight() {
        if (height >= 0) {
            return height;
        }

        Font font = Minecraft.getInstance().font;
        int calculatedHeight = 0;
        boolean lastEmpty = false;

        for (TextData data : textElements) {
            if (data.text.equals("\n")) {
                if (lastEmpty) {
                    calculatedHeight += font.lineHeight;
                }

                lastEmpty = true;
                continue;
            }

            lastEmpty = false;

            if (data.paragraph) {
                calculatedHeight += font.lineHeight * 1.6D;
            }

            Component component = getFormattedComponent(data);
            List<FormattedCharSequence> split = font.split(component, width);

            calculatedHeight += split.size() * font.lineHeight;
        }

        return calculatedHeight;
    }

    @Override
    public void drawElement(GuiGraphics graphics, int mouseX, int mouseY) {
        Font font = Minecraft.getInstance().font;

        int x = 0;
        int y = 0;

        for (TextData data : textElements) {
            if (data.text.equals("\n")) {
                x = 0;
                y += font.lineHeight;
                continue;
            }

            if (data.paragraph) {
                x = 0;
                y += font.lineHeight * 1.6D;
            }

            Component component = getFormattedComponent(data);
            List<FormattedCharSequence> split = font.split(component, width);

            for (int i = 0; i < split.size(); i++) {
                FormattedCharSequence line = split.get(i);

                graphics.drawString(
                        font,
                        line,
                        x,
                        y,
                        0xFFFFFFFF,
                        data.dropshadow
                );

                if (i == split.size() - 1) {
                    x += font.width(line);
                } else {
                    y += font.lineHeight;
                }
            }
        }
    }

    private Component getFormattedComponent(TextData data) {
        Style style = Style.EMPTY;

        ChatFormatting color = ChatFormatting.getByName(data.color);

        if (color != null) {
            style = style.applyFormat(color);
        }

        style = style
                .withBold(data.bold)
                .withItalic(data.italic)
                .withUnderlined(data.underlined)
                .withStrikethrough(data.strikethrough)
                .withObfuscated(data.obfuscated);

        return Component.literal(data.text).setStyle(style);
    }

    public void addData(TextData textData) {
        textElements.add(textData);
        setHeight(-1);
    }
}