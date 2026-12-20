package dragonshoard.arboretum.book.gui.elements;

import dragonshoard.arboretum.api.gui.GuiElementAlignment;
import dragonshoard.arboretum.api.gui.events.GuiEvent;
import dragonshoard.arboretum.api.gui.style.ITextStyle;
import dragonshoard.arboretum.api.gui.style.TextStyleBuilder;
import dragonshoard.arboretum.book.data.IndexEntry;
import dragonshoard.arboretum.book.gui.GuiForesterBook;
import dragonshoard.arboretum.book.gui.GuiForestryBookPages;
import dragonshoard.arboretum.core.gui.elements.LabelElement;
import dragonshoard.arboretum.core.gui.elements.layouts.VerticalLayout;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class IndexElement extends VerticalLayout {
    private static final ITextStyle INDEX_STYLE =
            new TextStyleBuilder().unicode(true).color(0x000000).build();

    public IndexElement(int xPos, int yPos, IndexEntry[] data) {
        super(xPos, yPos, 108);

        for (IndexEntry index : data) {
            add(new IndexEntryElement(index));
        }
    }

    private class IndexEntryElement extends LabelElement {
        private final IndexEntry data;

        public IndexEntryElement(IndexEntry data) {
            super(
                    0,
                    0,
                    -1,
                    9,
                    data.title,
                    GuiElementAlignment.TOP_LEFT,
                    INDEX_STYLE
            );

            setWidth(getWidth() + FONT.width(" > "));
            this.data = data;

            addSelfEventHandler(GuiEvent.DownEvent.class, event -> {
                GuiForesterBook bookGui = GuiForesterBook.getGuiScreen();

                if (bookGui instanceof GuiForestryBookPages pagesGui) {
                    pagesGui.switchPage(data.page);
                }
            });
        }

        @Override
        public void drawElement(GuiGraphics graphics, int mouseX, int mouseY) {
            boolean mouseOver = isMouseOver();

            String prefix = mouseOver
                    ? ChatFormatting.GOLD + " > "
                    : ChatFormatting.DARK_GRAY + "- ";

            graphics.drawString(
                    FONT,
                    prefix + text,
                    0,
                    0,
                    style.getColor(),
                    false
            );
        }

        @Override
        public boolean canMouseOver() {
            return true;
        }
    }
}