
package dragonshoard.arboretum.core.gui.elements;

import com.google.common.collect.ImmutableMap;

import dragonshoard.arboretum.api.gui.GuiElementAlignment;
import dragonshoard.arboretum.api.gui.ILabelElement;
import dragonshoard.arboretum.api.gui.style.ITextStyle;
import dragonshoard.arboretum.core.utils.GuiElementUtil;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LabelElement extends GuiElement implements ILabelElement {
    public static final Font FONT = Minecraft.getInstance().font;

    protected ITextStyle style;
    protected String text;
    protected String rawText;
    protected boolean textLength = false;

    public LabelElement(String text, GuiElementAlignment align, ITextStyle style) {
        this(0, 0, -1, FONT.lineHeight, text, align, style);
    }

    public LabelElement(
            int xPos,
            int yPos,
            int width,
            int height,
            String text,
            GuiElementAlignment align,
            ITextStyle style) {
        super(xPos, yPos, width, height);

        this.textLength = width < 0;
        this.style = style;
        this.rawText = text;
        this.text = GuiElementUtil.getFormattedString(style, text);

        setAlign(align);

        if (textLength) {
            setWidth(FONT.width(this.text));
        }
    }

    @Override
    public ILabelElement setStyle(ITextStyle style) {
        this.style = style;
        this.text = GuiElementUtil.getFormattedString(style, rawText);

        if (textLength) {
            setWidth(FONT.width(this.text));
        }

        return this;
    }

    @Override
    public ITextStyle getStyle() {
        return style;
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public ILabelElement setText(String text) {
        this.rawText = text;
        this.text = GuiElementUtil.getFormattedString(style, text);

        if (textLength) {
            setWidth(FONT.width(this.text));
        }

        return this;
    }

    @Override
    public String getRawText() {
        return rawText;
    }

    @Override
    public Collection<String> getLines() {
        return Collections.singletonList(text);
    }

    @Override
    public Map<ITextStyle, String> getRawLines() {
        return ImmutableMap.of(style, rawText);
    }

    @Override
    public void drawElement(int mouseX, int mouseY) {
        // Retained for compatibility with IGuiElement.
    }

    @Override
    public void drawElement(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(FONT, text, 0, 0, style.getColor(), false);
    }
}
