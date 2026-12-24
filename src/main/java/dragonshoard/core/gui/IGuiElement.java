
package dragonshoard.core.gui;

import java.util.List;

import dragonshoard.core.gui.pos.IGuiArea;
import net.minecraft.client.gui.GuiGraphics;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface IGuiElement
        extends IGuiArea, ITooltipElement, IHelpElement {

    default void drawBackground(
            GuiGraphics graphics,
            float partialTicks
    ) {
    }

    default void drawForeground(
            GuiGraphics graphics,
            float partialTicks
    ) {
    }

    default void tick() {
    }

    default List<IGuiElement> getThisAndChildrenAt(
            double x,
            double y
    ) {
        if (contains(x, y)) {
            return List.of(this);
        }

        return List.of();
    }

    default String getDebugInfo(List<String> info) {
        return toString();
    }
}
