package dragonshoard.arboretum.core.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.render.ColourProperties;

public class TextLayoutHelper {
    private static final int LINE_HEIGHT = 12;

    private final GuiForestry<?> guiForestry;
    private final int defaultFontColor;

    public int column0;
    public int column1;
    public int column2;
    public int line;

    public TextLayoutHelper(
            GuiForestry<?> guiForestry,
            ColourProperties fontColour) {
        this.guiForestry = guiForestry;
        this.defaultFontColor = fontColour.get("gui.screen");
    }

    public void startPage() {
        line = LINE_HEIGHT;
    }

    public void startPage(int column0, int column1) {
        startPage(column0, column1, 0);
    }

    public void startPage(int column0, int column1, int column2) {
        this.column0 = column0;
        this.column1 = column1;
        this.column2 = column2;

        startPage();
    }

    public int getLineY() {
        return line;
    }

    public void newLine() {
        line += LINE_HEIGHT;
    }

    public void newLineCompressed() {
        line += LINE_HEIGHT - 2;
    }

    public void newLine(int lineHeight) {
        line += lineHeight;
    }

    public void endPage() {
        // No matrix state is required for text layout in Minecraft 1.20.1.
    }

    public void drawRow(
            String text0,
            String text1,
            String text2,
            int colour0,
            int colour1,
            int colour2) {
        drawLine(text0, column0, colour0);
        drawLine(text1, column1, colour1);
        drawLine(text2, column2, colour2);
    }

    public void drawLine(String text, int x) {
        drawLine(text, x, defaultFontColor);
    }

    public void drawSplitLine(String text, int x, int maxWidth) {
        drawSplitLine(text, x, maxWidth, defaultFontColor);
    }

    public void drawCenteredLine(String text, int x, int color) {
        drawCenteredLine(text, x, guiForestry.getSizeX(), color);
    }

    public void drawCenteredLine(
            String text,
            int x,
            int width,
            int color) {
        drawCenteredLine(text, x, 0, width, color);
    }

    public void drawCenteredLine(
            String text,
            int x,
            int y,
            int width,
            int color) {
        drawCenteredLine(text, x, y, width, color, true);
    }

    public void drawCenteredLine(
            String text,
            int x,
            int y,
            int width,
            int color,
            boolean dropShadow) {
        GuiGraphics graphics = getGraphics();
        Font font = guiForestry.getFontRenderer();

        graphics.drawString(
                font,
                text,
                guiForestry.getGuiLeft() + x + getCenteredOffset(text, width),
                guiForestry.getGuiTop() + y + line,
                color,
                dropShadow);
    }

    public void drawLine(String text, int x, int color) {
        drawLine(text, x, 0, color);
    }

    public void drawLine(String text, int x, int y, int color) {
        GuiGraphics graphics = getGraphics();

        graphics.drawString(
                guiForestry.getFontRenderer(),
                text,
                guiForestry.getGuiLeft() + x,
                guiForestry.getGuiTop() + y + line,
                color);
    }

    public void drawSplitLine(
            String text,
            int x,
            int maxWidth,
            int color) {
        GuiGraphics graphics = getGraphics();

        graphics.drawWordWrap(
                guiForestry.getFontRenderer(),
                Component.literal(text),
                guiForestry.getGuiLeft() + x,
                guiForestry.getGuiTop() + line,
                maxWidth,
                color);
    }

    public int getCenteredOffset(String string) {
        return getCenteredOffset(string, guiForestry.getSizeX());
    }

    public int getCenteredOffset(String string, int xWidth) {
        return (xWidth - guiForestry.getFontRenderer().width(string)) / 2;
    }

    @Nullable
    private GuiGraphics graphics;

    public void setGraphics(GuiGraphics graphics) {
        this.graphics = graphics;
    }

    private GuiGraphics getGraphics() {
        if (graphics == null) {
            throw new IllegalStateException(
                    "TextLayoutHelper can only draw while the Forestry GUI is rendering.");
        }

        return graphics;
    }
    
    
}
