package dragonshoard.arboretum.sorting.gui;

import javax.annotation.Nullable;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import dragonshoard.arboretum.api.genetics.IFilterLogic;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import dragonshoard.arboretum.core.gui.widgets.Widget;
import dragonshoard.arboretum.core.gui.widgets.WidgetScrollBar;
import dragonshoard.arboretum.sorting.gui.widgets.RuleWidget;
import dragonshoard.arboretum.sorting.gui.widgets.SelectionWidget;
import dragonshoard.arboretum.sorting.gui.widgets.SpeciesWidget;
import dragonshoard.arboretum.sorting.tiles.IFilterContainer;
import dragonshoard.core.client.gui.Drawable;

public class GuiGeneticFilter extends GuiForestryTitled<ContainerGeneticFilter> {

    private final IFilterContainer tile;
    private final WidgetScrollBar scrollBar;

    public final SelectionWidget selection;

    @Nullable
    private EditBox searchField;

    public GuiGeneticFilter(IFilterContainer tile, Inventory inventory) {
        super(
                Constants.TEXTURE_PATH_GUI + "/filter.png",
                new ContainerGeneticFilter(0, inventory, tile),
                inventory,
                Component.empty(),
                tile
        );

        this.tile = tile;
        this.imageHeight = 222;
        this.imageWidth = 212;

        for (int i = 0; i < 6; i++) {
            Direction facing = Direction.from3DDataValue(i);
            widgetManager.add(new RuleWidget(
                    widgetManager,
                    8 + 36,
                    18 + i * 18,
                    facing,
                    this
            ));
        }

        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 3; j++) {
                for (int k = 0; k < 2; k++) {
                    widgetManager.add(new SpeciesWidget(
                            widgetManager,
                            44 + 36 + j * 45 + k * 18,
                            18 + i * 18,
                            Direction.from3DDataValue(i),
                            j,
                            k == 0,
                            this
                    ));
                }
            }
        }

        this.scrollBar = new WidgetScrollBar(
                widgetManager,
                157 + 36,
                150,
                12,
                64,
                new Drawable(
                        new ResourceLocation(Constants.TEXTURE_PATH_GUI + "/container/creative_inventory/tabs.png"),
                        232,
                        0,
                        12,
                        15
                )
        );

        widgetManager.add(this.selection = new SelectionWidget(
                widgetManager,
                0,
                134,
                scrollBar,
                this
        ));

        widgetManager.add(scrollBar);
        scrollBar.setVisible(false);
    }

    public <S> void onModuleClick(ISelectableProvider<S> provider) {
        if (selection.isSame(provider)) {
            deselectFilter();
        } else {
            selectFilter(provider);
        }
    }

    private <S> void selectFilter(ISelectableProvider<S> provider) {
        selection.setProvider(provider);

        if (searchField != null) {
            searchField.setVisible(true);
            searchField.setEditable(true);
        }

        selection.filterEntries(searchField != null ? searchField.getValue() : "");

        for (Slot slot : menu.slots) {
            if (slot instanceof SlotGeneticFilter filter) {
                filter.setEnabled(false);
            }
        }
    }

    private void deselectFilter() {
        selection.setProvider(null);

        if (searchField != null) {
            searchField.setVisible(false);
            searchField.setEditable(false);
        }

        scrollBar.setVisible(false);

        for (Slot slot : menu.slots) {
            if (slot instanceof SlotGeneticFilter filter) {
                filter.setEnabled(true);
            }
        }
    }

    @Override
    protected void init() {
        super.init();

        String oldString = searchField != null ? searchField.getValue() : "";

        searchField = new EditBox(
                font,
                leftPos + selection.getX() + 89 + 36,
                topPos + selection.getY() + 4,
                80,
                font.lineHeight,
                Component.empty()
        );

        searchField.setMaxLength(50);
        searchField.setBordered(false);
        searchField.setTextColor(0xFFFFFF);
        searchField.setValue(oldString);
        searchField.setVisible(selection.getLogic() != null);
        searchField.setEditable(selection.getLogic() != null);

        addRenderableWidget(searchField);
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (searchField != null && searchField.charTyped(codePoint, modifiers)) {
            scrollBar.setValue(0);
            selection.filterEntries(searchField.getValue());
            return true;
        }

        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchField != null && searchField.keyPressed(keyCode, scanCode, modifiers)) {
            scrollBar.setValue(0);
            selection.filterEntries(searchField.getValue());
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Nullable
    @Override
    protected Slot getSlotAtPosition(int mouseX, int mouseY) {
        Slot slot = super.getSlotAtPosition(mouseX, mouseY);

        if (slot instanceof SlotGeneticFilter && selection.getLogic() != null) {
            return null;
        }

        return slot;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
        boolean handled = super.mouseClicked(mouseX, mouseY, mouseButton);

        Widget widget = widgetManager.getAtPosition(
                (int) mouseX - leftPos,
                (int) mouseY - topPos
        );

        if (widget == null) {
            deselectFilter();
        }

        return handled;
    }

    @Override
    protected void addLedgers() {
        addHintLedger("filter");
    }

    public IFilterLogic getLogic() {
        return tile.getLogic();
    }
}