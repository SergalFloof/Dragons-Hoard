package dragonshoard.arboretum.worktable.gui.widgets;

import net.minecraft.client.gui.GuiGraphics;
import dragonshoard.arboretum.core.gui.widgets.Widget;
import dragonshoard.arboretum.core.gui.widgets.WidgetManager;
import dragonshoard.arboretum.worktable.gui.ContainerWorktable;
import dragonshoard.core.util.SoundUtil;

public class ClearWorktable extends Widget {

    public ClearWorktable(WidgetManager manager, int xPos, int yPos) {
        super(manager, xPos, yPos);
        width = 7;
        height = 7;
    }

    @Override
    public void draw(GuiGraphics graphics, int startX, int startY) {
        // This widget has no visual of its own.
    }

    @Override
    public void handleMouseClick(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton != 0) {
            return;
        }

        ContainerWorktable.clearRecipe();
        SoundUtil.playButtonClick();
    }
}