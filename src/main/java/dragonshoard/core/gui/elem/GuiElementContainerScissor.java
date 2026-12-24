
package dragonshoard.core.gui.elem;

import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.json.BuildCraftJsonGui;
import dragonshoard.core.gui.pos.IGuiArea;

import net.minecraft.client.gui.GuiGraphics;

public class GuiElementContainerScissor extends GuiElementContainer2 {

    public final IGuiArea area;

    public GuiElementContainerScissor(BuildCraftJsonGui gui, IGuiArea area) {
        super((BuildCraftGui) gui);
        this.area = area;
    }

    @Override
    public double getX() {
        return this.area.getX();
    }

    @Override
    public double getY() {
        return this.area.getY();
    }

    @Override
    public double getWidth() {
        return this.area.getWidth();
    }

    @Override
    public double getHeight() {
        return this.area.getHeight();
    }

    @Override
    public void drawBackground(GuiGraphics graphics, float partialTicks) {
        enableScissor(graphics);

        try {
            for (IGuiElement element : getChildElements()) {
                element.drawBackground(graphics, partialTicks);
            }
        } finally {
            graphics.disableScissor();
        }
    }

    @Override
    public void drawForeground(GuiGraphics graphics, float partialTicks) {
        enableScissor(graphics);

        try {
            for (IGuiElement element : getChildElements()) {
                element.drawForeground(graphics, partialTicks);
            }
        } finally {
            graphics.disableScissor();
        }
    }

    private void enableScissor(GuiGraphics graphics) {
        int left = (int) Math.floor(this.area.getX());
        int top = (int) Math.floor(this.area.getY());
        int right = (int) Math.ceil(this.area.getEndX());
        int bottom = (int) Math.ceil(this.area.getEndY());

        graphics.enableScissor(left, top, right, bottom);
    }
}
