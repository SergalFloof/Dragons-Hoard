package dragonshoard.core.gui;

import buildcraft.lib.gui.elem.ToolTip;
import buildcraft.lib.gui.pos.IGuiArea;
import dragonshoard.core.gui.help.ElementHelpInfo;

import java.util.List;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface IGuiElement
        extends IGuiArea, ITooltipElement, IHelpElement {

    default void drawBackground(float partialTicks) {
    }

    default void drawForeground(float partialTicks) {
    }

    default void tick() {
    }

    default void addToolTips(List<ToolTip> tooltips) {
    }

    default void addHelpElements(List<ElementHelpInfo.HelpPosition> elements) {
    }

    default List<IGuiElement> getThisAndChildrenAt(double x, double y) {
        if (contains(x, y)) {
            return List.of(this);
        }

        return List.of();
    }

    default String getDebugInfo(List<String> info) {
        return toString();
    }
}