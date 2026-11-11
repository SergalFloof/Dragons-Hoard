package dragonshoard.forestry.sorting.gui.widgets;

import javax.annotation.Nullable;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.tooltips.ToolTip;
import dragonshoard.forestry.core.gui.widgets.Widget;
import dragonshoard.forestry.core.gui.widgets.WidgetManager;
import dragonshoard.forestry.core.gui.widgets.WidgetScrollBar;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.sorting.gui.GuiGeneticFilter;
import dragonshoard.forestry.sorting.gui.ISelectableProvider;

public class SelectionWidget extends Widget {
    public static final ResourceLocation TEXTURE = new ResourceLocation(
            Constants.MOD_ID,
            Constants.TEXTURE_PATH_GUI + "/filter_selection.png"
    );

    final WidgetScrollBar scrollBar;

    @Nullable
    private SelectionLogic logic;

    final GuiGeneticFilter gui;

    public SelectionWidget(
            WidgetManager manager,
            int xPos,
            int yPos,
            WidgetScrollBar scrollBar,
            GuiGeneticFilter gui
    ) {
        super(manager, xPos, yPos);
        this.width = 212;
        this.height = 88;
        this.scrollBar = scrollBar;
        this.gui = gui;
    }

    public <S> void setProvider(@Nullable ISelectableProvider<S> provider) {
        if (provider == null) {
            logic = null;
        } else {
            this.logic = new SelectionLogic<>(this, provider);
        }
    }

    public boolean isSame(ISelectableProvider<?> provider) {
        return logic != null && logic.isSame(provider);
    }

    @Nullable
    public SelectionLogic getLogic() {
        return logic;
    }

    @Override
    public void draw(GuiGraphics graphics, int startX, int startY) {
        if (logic == null) {
            return;
        }

        int x = startX + xPos;
        int y = startY + yPos;

        graphics.blit(TEXTURE, x, y, 0, 0, width, height);

        logic.draw(graphics);

        graphics.drawString(
                manager.minecraft.font,
                Translator.translateToLocal("for.gui.filter.seletion"),
                x + 12,
                y + 4,
                manager.gui.getFontColor().get("gui.title"),
                false
        );
    }

    @Override
    public boolean isMouseOver(int mouseX, int mouseY) {
        return logic != null && super.isMouseOver(mouseX, mouseY);
    }

    @Nullable
    @Override
    public ToolTip getToolTip(int mouseX, int mouseY) {
        if (logic == null) {
            return null;
        }

        return logic.getToolTip(mouseX, mouseY);
    }

    @Override
    public void handleMouseClick(int mouseX, int mouseY, int mouseButton) {
        if (logic == null) {
            return;
        }

        logic.select(mouseX, mouseY);
    }

    public void filterEntries(String filter) {
        if (logic == null) {
            return;
        }

        logic.filterEntries(filter);
    }
}