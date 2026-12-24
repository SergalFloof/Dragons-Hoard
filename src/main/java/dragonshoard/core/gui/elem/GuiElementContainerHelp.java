
package dragonshoard.core.gui.elem;

import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.help.ElementHelpInfo.HelpPosition;
import dragonshoard.core.gui.pos.IGuiPosition;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.gui.GuiGraphics;

@Deprecated
public class GuiElementContainerHelp implements IGuiElement {

    public final BuildCraftGui gui;
    private final IGuiPosition position;
    private final List<IGuiElement> internalElements = new ArrayList<>();

    private double width;
    private double height;
    private boolean calc = false;

    public GuiElementContainerHelp(BuildCraftGui gui, IGuiPosition position) {
        this.gui = gui;
        this.position = position;
    }

    private void recalcSize() {
        this.calc = true;
        this.width = 0.0D;
        this.height = 0.0D;

        for (IGuiElement element : this.internalElements) {
            this.width = Math.max(this.width, element.getEndX());
            this.height = Math.max(this.height, element.getEndY());
        }

        this.calc = false;
    }

    public void add(IGuiElement element) {
        this.internalElements.add(element);
        recalcSize();
    }

    public void addAll(IGuiElement... elements) {
        Collections.addAll(this.internalElements, elements);
        recalcSize();
    }

    public void addAll(Collection<IGuiElement> elements) {
        this.internalElements.addAll(elements);
        recalcSize();
    }

    @Override
    public double getX() {
        return this.calc ? 0.0D : this.position.getX();
    }

    @Override
    public double getY() {
        return this.calc ? 0.0D : this.position.getY();
    }

    @Override
    public double getWidth() {
        return this.width;
    }

    @Override
    public double getHeight() {
        return this.height;
    }

    @Override
    public void drawBackground(GuiGraphics graphics, float partialTicks) {
        for (IGuiElement element : this.internalElements) {
            element.drawBackground(graphics, partialTicks);
        }
    }

    @Override
    public void drawForeground(GuiGraphics graphics, float partialTicks) {
        for (IGuiElement element : this.internalElements) {
            element.drawForeground(graphics, partialTicks);
        }
    }

    @Override
    public void addToolTips(List<ToolTip> tooltips) {
        for (IGuiElement element : this.internalElements) {
            element.addToolTips(tooltips);
        }
    }

    @Override
    public void addHelpElements(List<HelpPosition> elements) {
        for (IGuiElement element : this.internalElements) {
            element.addHelpElements(elements);
        }
    }
}
