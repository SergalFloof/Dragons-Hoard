
package dragonshoard.core.gui.elem;

import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.help.ElementHelpInfo.HelpPosition;
import dragonshoard.core.gui.pos.IGuiPosition;

import java.util.List;

import net.minecraft.client.gui.GuiGraphics;

public class GuiElementContainerResizing extends GuiElementContainer2 {

    public final IGuiPosition childRoot;

    private double minX;
    private double minY;
    private double maxX;
    private double maxY;

    public GuiElementContainerResizing(BuildCraftGui gui, IGuiPosition childRoot) {
        super(gui);
        this.childRoot = childRoot;
        this.minX = this.maxX = childRoot.getX();
        this.minY = this.maxY = childRoot.getY();
    }

    public double getX() {
        return this.childRoot.getX() + this.minX;
    }

    public double getY() {
        return this.childRoot.getY() + this.minY;
    }

    public double getWidth() {
        return this.maxX - this.minX;
    }

    public double getHeight() {
        return this.maxY - this.minY;
    }

    public void calculateSizes() {
        this.maxX = this.minX = this.maxY = this.minY = 0.0D;

        double x = this.childRoot.getX();
        double y = this.childRoot.getY();

        double x1 = x;
        double x0 = x;
        double y1 = y;
        double y0 = y;

        for (IGuiElement elem : getChildElements()) {
            x0 = Math.min(x0, elem.getX());
            y0 = Math.min(y0, elem.getY());
            x1 = Math.max(x1, elem.getEndX());
            y1 = Math.max(y1, elem.getEndY());
        }

        this.minX = x0 - x;
        this.maxX = x1 - x;
        this.minY = y0 - y;
        this.maxY = y1 - y;
    }

    @Override
    public void drawBackground(GuiGraphics graphics, float partialTicks) {
        for (IGuiElement elem : getChildElements()) {
            elem.drawBackground(graphics, partialTicks);
        }
    }

    @Override
    public void drawForeground(GuiGraphics graphics, float partialTicks) {
        for (IGuiElement elem : getChildElements()) {
            elem.drawForeground(graphics, partialTicks);
        }
    }

    @Override
    public void addToolTips(List<ToolTip> tooltips) {
        super.addToolTips(tooltips);
    }

    @Override
    public void addHelpElements(
            List<dragonshoard.core.gui.help.ElementHelpInfo.HelpPosition> elements) {
        for (IGuiElement elem : getChildElements()) {
            elem.addHelpElements(elements);
        }
    }
}
