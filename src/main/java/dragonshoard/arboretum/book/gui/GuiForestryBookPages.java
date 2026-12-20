
package dragonshoard.arboretum.book.gui;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.book.IBookCategory;
import dragonshoard.arboretum.api.book.IBookEntry;
import dragonshoard.arboretum.api.book.IForesterBook;
import dragonshoard.arboretum.api.gui.IElementGroup;
import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.book.gui.buttons.GuiButtonBack;
import dragonshoard.arboretum.book.gui.buttons.GuiButtonPage;
import dragonshoard.arboretum.book.gui.buttons.GuiButtonSubEntry;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GuiForestryBookPages extends GuiForesterBook {

    private final IBookCategory category;
    private final IBookEntry entry;

    @Nullable
    private final IBookEntry parent;

    private final List<GuiButtonSubEntry> subButtons = new ArrayList<>();
    private final List<IGuiElement> pages;

    private int pageIndex = 0;

    private final IElementGroup leftPage;
    private final IElementGroup rightPage;

    private int nextPage = -1;
    private int lastPage = -1;

    public GuiForestryBookPages(
            IForesterBook book,
            IBookCategory category,
            IBookEntry entry,
            @Nullable IBookEntry parent) {

        super(book);

        this.category = category;
        this.entry = entry;
        this.parent = parent;

        leftPage = window.pane(
                LEFT_PAGE_START_X,
                LEFT_PAGE_START_Y,
                PAGE_WIDTH,
                PAGE_HEIGHT
        );

        rightPage = window.pane(
                RIGHT_PAGE_START_X,
                RIGHT_PAGE_START_Y,
                PAGE_WIDTH,
                PAGE_HEIGHT
        );

        pages = List.copyOf(
                entry.getPageFactory().load(
                        entry,
                        PAGE_HEIGHT - 13,
                        PAGE_HEIGHT,
                        PAGE_WIDTH
                )
        );

        setPages(0);
    }

    private void setPages(int index) {
        leftPage.clear();
        rightPage.clear();

        if (pages.isEmpty()) {
            pageIndex = 0;
            return;
        }

        if (index < 0 || index >= pages.size()) {
            pageIndex = 0;
            return;
        }

        leftPage.add(pages.get(index));

        if (pages.size() > index + 1) {
            rightPage.add(pages.get(index + 1));
        }

        pageIndex = index;
    }

    public void switchPage(int page) {
        if (page % 2 == 1) {
            page--;
        }

        nextPage = page;
    }

    @Override
    public void tick() {
        super.tick();

        if (nextPage >= 0) {
            lastPage = pageIndex;
            setPages(nextPage);
            nextPage = -1;
            rebuildWidgets();
        }
    }

    @Override
    protected void initButtons(
            GuiButtonPage leftButton,
            GuiButtonPage rightButton,
            GuiButtonBack backButton) {

        leftButton.visible = pageIndex > 0;
        rightButton.visible = pages.size() > pageIndex + 2;

        leftButton.setOnPress(() -> changePage(-2));
        rightButton.setOnPress(() -> changePage(2));

        backButton.setOnPress(this::handleBack);
    }

    private void changePage(int offset) {
        setPages(pageIndex + offset);

        if (lastPage >= 0) {
            lastPage = -1;
        }

        rebuildWidgets();
    }

    @Override
    protected void init() {
        super.init();

        subButtons.clear();

        IBookEntry firstEntry = parent != null ? parent : entry;

        addSubEntryButton(
                firstEntry,
                guiLeft - 24,
                guiTop + 12
        );

        IBookEntry[] subEntries = firstEntry.getSubEntries();

        for (int i = 0; i < subEntries.length; i++) {
            IBookEntry subEntry = subEntries[i];

            addSubEntryButton(
                    subEntry,
                    guiLeft - 24,
                    guiTop + 12 + ((i + 1) * 22)
            );
        }
    }

    private void addSubEntryButton(IBookEntry subEntry, int x, int y) {
        GuiButtonSubEntry button = new GuiButtonSubEntry(
                0,
                x,
                y,
                subEntry,
                entry
        );

        button.setOnPress(() -> openSubEntry(subEntry));

        subButtons.add(button);
        addRenderableWidget(button);
    }

    private void openSubEntry(IBookEntry subEntry) {
        IBookEntry firstEntry = parent != null ? parent : entry;

        Minecraft.getInstance().setScreen(
                new GuiForestryBookPages(
                        book,
                        category,
                        subEntry,
                        firstEntry
                )
        );
    }

    @Override
    protected List<String> getTooltip(int mouseX, int mouseY) {
        List<String> tooltip = new LinkedList<>();

        for (GuiButtonSubEntry subEntry : subButtons) {
            if (subEntry.isMouseOver(mouseX, mouseY)) {
                tooltip.addAll(subEntry.getToolTip());
            }
        }

        return tooltip;
    }

    @Override
    protected Component getBookTitle() {
        return Component.literal(entry.getTitle());
    }

    private void handleBack() {
        if (lastPage >= 0) {
            setPages(lastPage);
            lastPage = -1;
            rebuildWidgets();
        } else {
            displayEntries();
        }
    }

    private void displayEntries() {
        Minecraft.getInstance().setScreen(
                new GuiForestryBookEntries(book, category)
        );
    }
}
