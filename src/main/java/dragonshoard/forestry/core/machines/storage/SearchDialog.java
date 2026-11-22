package dragonshoard.forestry.core.machines.storage;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import dragonshoard.forestry.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.controls.ControlCheckbox;
import dragonshoard.forestry.core.gui.controls.ControlTextEdit;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.controls.scroll.ControlScrollableContent;
import dragonshoard.binnie.core.gui.events.EventTextEdit;
import dragonshoard.forestry.core.gui.geometry.Border;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.minecraft.Dialog;
import dragonshoard.forestry.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlot;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BlockItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.HashMap;

@OnlyIn(Dist.CLIENT)
public class SearchDialog extends Dialog {

    private final Control slotGrid;
    private final WindowCompartment windowCompartment;

    private String textSearch = "";
    private boolean sortByName;
    private boolean includeItems;
    private boolean includeBlocks;

    public SearchDialog(WindowCompartment windowCompartment) {
        super(windowCompartment, 252, 192);

        this.windowCompartment = windowCompartment;

        ControlScrollableContent<IWidget> scroll = new SearchScrollContent(this);
        this.slotGrid = new Control(scroll, 1, 1, 108, 18);
        scroll.setScrollableContent(this.slotGrid);

        new ControlPlayerInventory(this, true);

        new ControlTextEdit(this, 16, 16, 100, 14)
                .addEventHandler(EventTextEdit.class, event -> {
                    this.textSearch = event.getValue();
                    this.updateSearch();
                });

        this.includeItems = true;
        this.includeBlocks = true;

        new SortAlphabeticalCheckbox(this);
        new IncludeItemsCheckbox(this);
        new IncludeBlocksCheckbox(this);

        this.updateSearch();
    }

    private void updateSearch() {
        Map<Integer, String> slotIds = new HashMap<>();
        Container inventory = this.windowCompartment.getInventory();

        for (int i = 0; i < inventory.getContainerSize(); ++i) {
            ItemStack stack = inventory.getItem(i);

            if (stack.isEmpty()) {
                continue;
            }

            String name = stack.getHoverName().getString().toLowerCase();

            if (this.textSearch != null && !name.contains(this.textSearch.toLowerCase())) {
                continue;
            }

            boolean isBlock = stack.getItem() instanceof BlockItem;

            if (!this.includeBlocks && isBlock) {
                continue;
            }

            if (!this.includeItems && !isBlock) {
                continue;
            }

            slotIds.put(i, name);
        }

        if (this.sortByName) {
            Map<Integer, String> sorted = new LinkedHashMap<>();

            slotIds.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue(String.CASE_INSENSITIVE_ORDER))
                    .forEach(entry -> sorted.put(entry.getKey(), entry.getValue()));

            slotIds = sorted;
        }

        int x = 0;
        int y = 0;

        int width = 108;
        int height = 2 + 18 * (1 + (slotIds.size() - 1) / 6);

        this.slotGrid.deleteAllChildren();
        this.slotGrid.setSize(new Point(width, height));

        for (int slotId : slotIds.keySet()) {
            new ControlSlot.Builder(this.slotGrid, x, y).assign(slotId);

            x += 18;

            if (x >= width) {
                x = 0;
                y += 18;
            }
        }

        while (y < 108 || x != 0) {
            new ControlSlot.Builder(this.slotGrid, x, y);

            x += 18;

            if (x >= width) {
                x = 0;
                y += 18;
            }
        }
    }

    private static class SearchScrollContent extends ControlScrollableContent<IWidget> {

        private final SearchDialog searchDialog;

        public SearchScrollContent(SearchDialog searchDialog) {
            super(searchDialog, 124, 16, 116, 92, 6);
            this.searchDialog = searchDialog;
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public void onRenderBackground(int guiWidth, int guiHeight) {
            RenderUtil.setColour(11184810);
            CraftGUI.RENDER.texture(
                    CraftGUITexture.OUTLINE,
                    this.getArea().inset(new Border(0, 6, 0, 0))
            );
        }
    }

    private static class SortAlphabeticalCheckbox extends ControlCheckbox {

        private final SearchDialog searchDialog;

        public SortAlphabeticalCheckbox(SearchDialog searchDialog) {
            super(searchDialog, 16, 40, 100, "Sort A-Z", searchDialog.sortByName);
            this.searchDialog = searchDialog;
        }

        @Override
        protected void onValueChanged(boolean value) {
            this.searchDialog.sortByName = value;
            this.searchDialog.updateSearch();
        }
    }

    private static class IncludeItemsCheckbox extends ControlCheckbox {

        private final SearchDialog searchDialog;

        public IncludeItemsCheckbox(SearchDialog searchDialog) {
            super(searchDialog, 16, 64, 100, "Include Items", searchDialog.includeItems);
            this.searchDialog = searchDialog;
        }

        @Override
        protected void onValueChanged(boolean value) {
            this.searchDialog.includeItems = value;
            this.searchDialog.updateSearch();
        }
    }

    private static class IncludeBlocksCheckbox extends ControlCheckbox {

        private final SearchDialog searchDialog;

        public IncludeBlocksCheckbox(SearchDialog searchDialog) {
            super(searchDialog, 16, 88, 100, "Include Blocks", searchDialog.includeBlocks);
            this.searchDialog = searchDialog;
        }

        @Override
        protected void onValueChanged(boolean value) {
            this.searchDialog.includeBlocks = value;
            this.searchDialog.updateSearch();
        }
    }
}