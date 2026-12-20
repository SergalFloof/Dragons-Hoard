
package dragonshoard.arboretum.book.gui;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.book.IBookCategory;
import dragonshoard.arboretum.api.book.IBookEntry;
import dragonshoard.arboretum.api.book.IForesterBook;
import dragonshoard.arboretum.book.gui.buttons.GuiButtonBack;
import dragonshoard.arboretum.book.gui.buttons.GuiButtonEntry;
import dragonshoard.arboretum.book.gui.buttons.GuiButtonPage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GuiForestryBookEntries extends GuiForesterBook {

    private final IBookCategory category;
    private int entryIndex = 0;

    public GuiForestryBookEntries(IForesterBook book, IBookCategory category) {
        super(book);
        this.category = category;
    }

    @Override
    protected void init() {
        super.init();

        int offset = entryIndex * 24;

        addEntryButtons(offset, LEFT_PAGE_START_X, LEFT_PAGE_START_Y);
        addEntryButtons(offset + 12, RIGHT_PAGE_START_X, RIGHT_PAGE_START_Y);
    }

    private void addEntryButtons(int indexStart, int xStart, int yStart) {
        List<IBookEntry> entries = new ArrayList<>(category.getEntries());

        if (indexStart >= entries.size()) {
            return;
        }

        int maxIndex = Math.min(indexStart + 12, entries.size());
        int yOffset = 0;

        for (int i = indexStart; i < maxIndex; i++) {
            IBookEntry entry = entries.get(i);

            GuiButtonEntry button = new GuiButtonEntry(
                    guiLeft + xStart,
                    guiTop + yStart + yOffset,
                    entry,
                    () -> displayEntry(entry)
            );

            addRenderableWidget(button);

            yOffset += Minecraft.getInstance().font.lineHeight + 2;
        }
    }

    @Override
    protected void initButtons(
            GuiButtonPage leftButton,
            GuiButtonPage rightButton,
            GuiButtonBack backButton) {

        leftButton.visible = entryIndex > 0;

        rightButton.visible =
                category.getEntries().size() > (entryIndex + 1) * 24;

        leftButton.setOnPress(() -> changePage(-1));
        rightButton.setOnPress(() -> changePage(1));

        backButton.setOnPress(this::displayCategories);
    }

    private void changePage(int direction) {
        int pageCount = (category.getEntries().size() + 23) / 24;

        int newIndex = entryIndex + direction;

        if (newIndex < 0 || newIndex >= pageCount) {
            return;
        }

        entryIndex = newIndex;
        rebuildWidgets();
    }

    private void displayEntry(IBookEntry entry) {
        Minecraft.getInstance().setScreen(
                new GuiForestryBookPages(book, category, entry, null)
        );
    }

    private void displayCategories() {
        Minecraft.getInstance().setScreen(
                new GuiForestryBookCategories(book)
        );
    }

    @Override
    protected Component getBookTitle() {
        return Component.literal(category.getLocalizedName());
    }
}
