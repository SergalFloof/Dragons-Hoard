
package dragonshoard.core.gui.elem;

import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.IContainingElement;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphics;

public class ScrollWindow implements IContainingElement {

    public final BuildCraftGui gui;
    public final IGuiArea area;
    public final List<IGuiElement> innerElements = new ArrayList<>();
    public final IGuiPosition basePosition = new ScrollingElement();

    private int scrollPosition = 0;

    public ScrollWindow(BuildCraftGui gui, IGuiArea area) {
        this.gui = gui;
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
    public List<IGuiElement> getChildElements() {
        return this.innerElements;
    }

    public void drawBackground(GuiGraphics graphics, float partialTicks) {
        for (IGuiElement element : this.innerElements) {
            element.drawBackground(graphics, partialTicks);
        }
    }

    public void drawForeground(GuiGraphics graphics, float partialTicks) {
        for (IGuiElement element : this.innerElements) {
            element.drawForeground(graphics, partialTicks);
        }
    }

    @Override
    public void addToolTips(List<ToolTip> tooltips) {
        if (this.area.contains(this.gui.mouse)) {
            for (IGuiElement element : this.innerElements) {
                element.addToolTips(tooltips);
            }
        }
    }

    @Override
    public void onMouseClicked(int button) {
        if (this.area.contains(this.gui.mouse)) {
            IContainingElement.super.onMouseClicked(button);
        }
    }

    public IGuiPosition calculateNextPosition() {
        if (this.innerElements.isEmpty()) {
            return this.basePosition;
        }

        return this.innerElements
                .get(this.innerElements.size() - 1)
                .getPosition(-1, 1);
    }

    public ScrollbarData calculateScrollbarData() {
        double totalHeight = 0.0D;

        for (IGuiElement element : this.innerElements) {
            totalHeight += element.getHeight();
        }

        return new ScrollbarData(
                getHeight(),
                totalHeight,
                this.scrollPosition
        );
    }

    public int getScrollPosition() {
        return this.scrollPosition;
    }

    public class ScrollbarData {

        public final double shownHeight;
        public final double totalHeight;
        public final double position;

        public ScrollbarData(
                double shownHeight,
                double totalHeight,
                double position
        ) {
            this.shownHeight = shownHeight;
            this.totalHeight = totalHeight;
            this.position = position;
        }

        public void setScrollPosition(double newPosition) {
            int rounded = (int) Math.round(newPosition);
            double maxDist = this.totalHeight - this.shownHeight;

            if (maxDist <= 0.0D) {
                ScrollWindow.this.scrollPosition = 0;
                return;
            }

            if (rounded + 1 > maxDist) {
                rounded = 1 + (int) maxDist;
            } else if (rounded < 0) {
                rounded = 0;
            }

            ScrollWindow.this.scrollPosition = rounded;
        }
    }

    private class ScrollingElement implements IGuiPosition {

        @Override
        public double getX() {
            return ScrollWindow.this.area.getX();
        }

        @Override
        public double getY() {
            return ScrollWindow.this.area.getY()
                    - ScrollWindow.this.scrollPosition;
        }
    }
}
