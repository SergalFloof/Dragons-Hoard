
package dragonshoard.forestry.core.gui.elements;

import javax.annotation.Nullable;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.genetics.IDatabasePlugin;
import dragonshoard.forestry.api.genetics.IDatabaseTab;
import dragonshoard.forestry.api.gui.IGuiElement;
import dragonshoard.forestry.api.gui.events.GuiEvent;
import dragonshoard.forestry.core.genetics.analyzer.AnalyzerTab;
import dragonshoard.forestry.core.gui.Drawable;
import dragonshoard.forestry.core.gui.elements.layouts.VerticalLayout;
import dragonshoard.forestry.core.utils.SoundUtil;

@OnlyIn(Dist.CLIENT)
public class GeneticAnalyzerTabs extends VerticalLayout {
    private static final Drawable SELECTED_BACKGROUND =
            new Drawable(GeneticAnalyzer.TEXTURE, 0, 166, 35, 26);

    private static final Drawable UNSELECTED_BACKGROUND =
            new Drawable(GeneticAnalyzer.TEXTURE, 0, 192, 35, 26);

    @Nullable
    public IDatabasePlugin databasePlugin;

    public final GeneticAnalyzer analyzer;

    private int selected = 0;

    public GeneticAnalyzerTabs(int xPos, int yPos, GeneticAnalyzer analyzer) {
        super(xPos, yPos, 35);
        setDistance(2);
        this.analyzer = analyzer;

        IDatabaseTab[] tabs = getTabs();

        for (int i = 0; i < 4; i++) {
            IDatabaseTab tab = tabs.length > i ? tabs[i] : null;
            Tab element = new Tab(0, 0, i);
            element.setTab(tab);
            add(element);
        }
    }

    private void select(int index) {
        this.selected = index;
    }

    public IDatabaseTab getSelected() {
        IGuiElement element = elements.get(selected);

        if (!(element instanceof Tab) || !element.isVisible()) {
            return AnalyzerTab.ANALYZE;
        }

        return ((Tab) element).tab;
    }

    public void setPlugin(@Nullable IDatabasePlugin plugin) {
        if (databasePlugin != plugin) {
            selected = 0;
            databasePlugin = plugin;

            IDatabaseTab[] tabs = getTabs();

            for (int i = 0; i < elements.size(); i++) {
                IGuiElement element = elements.get(i);

                if (element instanceof Tab tabElement) {
                    IDatabaseTab tab = tabs.length > i ? tabs[i] : null;
                    tabElement.setTab(tab);
                }
            }
        }
    }

    private IDatabaseTab[] getTabs() {
        if (databasePlugin == null) {
            return new IDatabaseTab[] { AnalyzerTab.ANALYZE };
        }

        return databasePlugin.getTabs();
    }

    private class Tab extends GuiElement {
        private final int index;

        @Nullable
        public IDatabaseTab tab;

        private ItemStack displayStack = ItemStack.EMPTY;

        public Tab(int xPos, int yPos, int index) {
            super(xPos, yPos, 35, 26);
            this.index = index;

            addSelfEventHandler(GuiEvent.DownEvent.class, event -> {
                if (isVisible()) {
                    select(index);
                    SoundUtil.playButtonClick();
                    analyzer.update();
                }
            });
        }

        @Override
        public boolean canMouseOver() {
            return true;
        }

        @Override
        public boolean isVisible() {
            return tab != null && super.isVisible();
        }

        public void setTab(@Nullable IDatabaseTab tab) {
            this.tab = tab;
            this.displayStack = tab != null
                    ? tab.getIconStack()
                    : ItemStack.EMPTY;
        }

        @Override
        public void drawElement(GuiGraphics graphics, int mouseX, int mouseY) {
            if (!isVisible()) {
                return;
            }

            int x = 0;
            Drawable background = selected == index
                    ? SELECTED_BACKGROUND
                    : UNSELECTED_BACKGROUND;

            if (selected != index) {
                x += 2;
            }

            background.draw(graphics, x, 0);

            if (!displayStack.isEmpty()) {
                graphics.renderItem(displayStack, x + 9, 5);
                graphics.renderItemDecorations(
                        net.minecraft.client.Minecraft.getInstance().font,
                        displayStack,
                        x + 9,
                        5);
            }
        }
    }
}
