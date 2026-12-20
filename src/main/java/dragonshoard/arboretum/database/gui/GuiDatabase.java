
package dragonshoard.arboretum.database.gui;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.ContainerForestry;
import dragonshoard.arboretum.core.gui.GuiAnalyzerProvider;
import dragonshoard.arboretum.core.gui.slots.SlotFilteredInventory;
import dragonshoard.arboretum.core.gui.widgets.IScrollable;
import dragonshoard.arboretum.core.gui.widgets.WidgetScrollBar;
import dragonshoard.arboretum.database.DatabaseHelper;
import dragonshoard.arboretum.database.DatabaseItem;
import dragonshoard.arboretum.database.gui.buttons.DatabaseButton;
import dragonshoard.arboretum.database.gui.buttons.GuiDatabaseButton;
import dragonshoard.arboretum.database.gui.widgets.WidgetDatabaseSlot;
import dragonshoard.arboretum.database.tiles.TileDatabase;
import dragonshoard.core.client.gui.Drawable;

public class GuiDatabase extends GuiAnalyzerProvider<ContainerDatabase>
        implements IScrollable {

    /* Constants */

    private static final ResourceLocation CREATIVE_TABS =
            new ResourceLocation(
                    Constants.MOD_ID,
                    Constants.TEXTURE_PATH_GUI
                            + "/container/creative_inventory/tabs.png"
            );

    private static final Drawable SCROLLBAR_SLIDER =
            new Drawable(CREATIVE_TABS, 232, 0, 12, 15);

    /* Attributes */

    public final TileDatabase tile;

    private final ArrayList<WidgetDatabaseSlot> slots = new ArrayList<>();

    private final ArrayList<DatabaseItem> sorted = new ArrayList<>();

    /* GUI Elements */

    @Nullable
    private EditBox searchField;

    private WidgetScrollBar scrollBar;

    /* State */

    private boolean markedForSorting = true;

    @Nullable
    private DatabaseItem selectedItem;

    /* Constructor */

    public GuiDatabase(TileDatabase tile, Inventory playerInventory) {
        this(
                new ContainerDatabase(tile, playerInventory),
                playerInventory,
                Component.empty()
        );
    }

    public GuiDatabase(
            ContainerDatabase menu,
            Inventory playerInventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/database_inventory.png",
                menu,
                playerInventory,
                title,
                menu.getTile(),
                7,
                140,
                20,
                true,
                menu.getTile().getInternalInventory().getContainerSize(),
                0
        );

        this.tile = menu.getTile();

        imageWidth = 218;
        imageHeight = 202;

        // Register inventory change watchers.
        // These slots are hidden and only used for synchronization.
        for (int i = ContainerForestry.PLAYER_INV_SLOTS;
             i < container.slots.size(); i++) {

            Slot slot = container.getSlot(i);

            if (slot instanceof SlotFilteredInventory databaseSlot) {
                databaseSlot.setChangeWatcher(this);
            }
        }

        // Create the 24 visible database slots.
        for (int i = 0; i < 24; i++) {
            WidgetDatabaseSlot slot =
                    new WidgetDatabaseSlot(widgetManager);

            slots.add(slot);
            widgetManager.add(slot);
        }

        // Create the scrollbar.
        scrollBar = new WidgetScrollBar(
                widgetManager,
                196,
                19,
                12,
                90,
                SCROLLBAR_SLIDER
        );

        widgetManager.add(scrollBar);

        scrollBar.setParameters(
                this,
                0,
                tile.getInternalInventory().getContainerSize() / 4 - 6,
                1
        );

        analyzer.init();
        analyzer.setSelectedSlot(-1);
    }

    /* Database access */

    @Nullable
    public DatabaseItem getSelectedItem() {
        return selectedItem;
    }

    /**
     * @return Number of valid database items.
     * The final entry is reserved for an empty slot.
     */
    public int getSize() {
        return sorted.size() - 1;
    }

    public int getRealSize() {
        return sorted.size();
    }

    public ItemStack getSelectedItemStack() {
        if (selectedItem == null) {
            return ItemStack.EMPTY;
        }

        return selectedItem.itemStack;
    }

    public void markForSorting() {
        markedForSorting = true;
    }

    @Nullable
    public DatabaseItem getItem(int index) {
        if (sorted.isEmpty()
                || index < 0
                || index >= sorted.size()) {
            return null;
        }

        return sorted.get(index);
    }

    /* Database sorting */

    private void updateItems(String searchText) {
        if (!markedForSorting) {
            return;
        }

        sorted.clear();

        List<DatabaseItem> items = new ArrayList<>();

        boolean firstEmpty = false;

        Container inventory = tile.getInternalInventory();

        for (int invIndex = 0;
             invIndex < inventory.getContainerSize();
             invIndex++) {

            ItemStack stack = inventory.getItem(invIndex).copy();

            if (!stack.isEmpty()) {
                items.add(new DatabaseItem(stack, invIndex));
                continue;
            }

            // Keep one empty entry for the database's empty slot.
            if (!firstEmpty) {
                firstEmpty = true;
                items.add(new DatabaseItem(stack, invIndex));
            }
        }

        DatabaseHelper.update(searchText, items, sorted);

        analyzer.updateSelected();

        updateViewedItems();

        markedForSorting = false;
    }

    /* Visible database slots */

    private void updateViewedItems() {
        int currentRow = scrollBar.getValue();

        if (currentRow < 0) {
            currentRow = 0;
        }

        Container inventory = tile.getInternalInventory();

        int inventorySize = inventory.getContainerSize();

        // Inventory index of the first visible slot.
        int slotStart = currentRow * 4;

        // Inventory index of the last visible slot.
        int slotEnd = Math.min(
                (currentRow + 6) * 4,
                inventorySize
        );

        // Starting row determines the alternating slot arrangement.
        byte startRow = (byte) (currentRow % 2);

        // Index of the empty entry in the sorted list.
        int emptySlot = sorted.size() - 1;

        for (int invIndex = slotStart;
             invIndex < slotEnd;
             invIndex++) {

            int x = invIndex % 4;
            int y = invIndex / 4 - currentRow;

            int yOffset;
            int xOffset;

            if (startRow == 0) {
                yOffset = 25;
                xOffset = 17;

                if (y % 2 == 1) {
                    xOffset = 38;
                    yOffset = 38;
                    y--;
                }
            } else {
                yOffset = 25;
                xOffset = 38;

                if (y % 2 == 1) {
                    yOffset = 38;
                    xOffset = 17;
                    y--;
                }
            }

            int xPos = xOffset + x * 42;
            int yPos = yOffset + y / 2 * 25;

            // Map inventory positions to their sorted database entries.
            int index = invIndex;

            if (sorted.isEmpty() || index >= sorted.size()) {
                index = emptySlot;
            }

            WidgetDatabaseSlot slot =
                    slots.get(invIndex - slotStart);

            slot.update(
                    xPos,
                    yPos,
                    index,
                    index != emptySlot
            );
        }

        // Clear unused display slots.
        for (int i = Math.max(0, slotEnd - slotStart);
             i < slots.size();
             i++) {

            slots.get(i).update(0, 0, -1, false);
        }
    }

    /* GUI initialization */

    @Override
    protected void init() {
        super.init();

        searchField = new EditBox(
                font,
                leftPos + 101,
                topPos + 6,
                80,
                font.lineHeight,
                Component.empty()
        );

        searchField.setMaxLength(50);
        searchField.setBordered(false);
        searchField.setTextColor(0xFFFFFF);

        searchField.setResponder(text -> {
            scrollBar.setValue(0);
            markForSorting();
        });

        addRenderableWidget(searchField);

        GuiDatabaseButton<Boolean> sortButton =
                new GuiDatabaseButton<>(
                        0,
                        leftPos - 18,
                        topPos,
                        DatabaseHelper.ascending,
                        this,
                        DatabaseButton.SORT_DIRECTION_BUTTON
                );

        sortButton.setOnPress(sortButton::onPressed);

        addRenderableWidget(sortButton);

        updateViewedItems();
    }

    /* Rendering */

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        String searchText = searchField != null
                ? searchField.getValue()
                : "";

        updateItems(searchText);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void addLedgers() {
        // Database has no additional ledgers.
    }

    @Override
    protected boolean centeredTitle() {
        return false;
    }

    /* Mouse interaction */

    @Override
    public boolean mouseClicked(
            double mouseX,
            double mouseY,
            int mouseButton
    ) {
        Slot slot = getSlotAtPosition(
                (int) mouseX,
                (int) mouseY
        );

        if (slot != null && slot.getSlotIndex() == -1) {
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    /* Analyzer integration */

    @Override
    protected void drawSelectedSlot(
            GuiGraphics graphics,
            int selectedSlot
    ) {
        // Currently not used.
    }

    @Override
    public ItemStack getSpecimen(int index) {
        DatabaseItem item = getSelectedItem();

        if (item == null) {
            return ItemStack.EMPTY;
        }

        return item.itemStack;
    }

    @Override
    public boolean onUpdateSelected() {
        int index = selectedItem == null
                ? -1
                : sorted.indexOf(selectedItem);

        if (index >= 0) {
            analyzer.setSelectedSlot(index);
            return true;
        }

        return false;
    }

    @Override
    public void onSelection(int index, boolean changed) {
        if (index < 0 || index >= sorted.size()) {
            selectedItem = null;
        } else {
            selectedItem = sorted.get(index);
        }
    }

    @Override
    public int getSelectedSlot(int index) {
        DatabaseItem item = getItem(index);

        if (item == null) {
            return -1;
        }

        return 1 + item.invIndex;
    }

    /* Scrollbar integration */

    @Override
    public void onScroll(int value) {
        updateViewedItems();
    }

    @Override
    public boolean isFocused(int mouseX, int mouseY) {
        return mouseX >= leftPos
                && mouseX < leftPos + imageWidth
                && mouseY >= topPos
                && mouseY < topPos + imageHeight;
    }

    /* Inventory change watcher */

    @Override
    public void onSlotChanged(Container inventory, int slot) {
        super.onSlotChanged(inventory, slot);

        markForSorting();
    }
}
