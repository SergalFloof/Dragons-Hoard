
package dragonshoard.arboretum.core.gui.elements;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.ListIterator;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.gui.IElementGroup;
import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.api.gui.IWindowElement;
import dragonshoard.arboretum.api.gui.events.ElementEvent;
import dragonshoard.arboretum.api.gui.events.GuiEvent;
import dragonshoard.arboretum.api.gui.events.GuiEventDestination;
import dragonshoard.arboretum.core.gui.IGuiSizable;
import dragonshoard.arboretum.core.gui.elements.layouts.ElementGroup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.Component;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * The root element of the GUI element hierarchy.
 *
 * @param <G> The screen associated with this window.
 */
@OnlyIn(Dist.CLIENT)
public class Window<G extends Screen & IGuiSizable>
        extends ElementGroup implements IWindowElement {

    protected final G gui;

    protected int mouseX = -1;
    protected int mouseY = -1;

    @Nullable
    private IGuiElement mousedOverElement;

    @Nullable
    private IGuiElement draggedElement;

    @Nullable
    private IGuiElement focusedElement;

    public Window(int width, int height, G gui) {
        super(0, 0, width, height);
        this.gui = gui;

        addEventHandler(ElementEvent.Deletion.class, deletion -> {
            IGuiElement element = deletion.getOrigin();

            if (isMouseOver(element)) {
                setMousedOverElement(null);
            }

            if (isDragged(element)) {
                setDraggedElement(null);
            }

            if (isFocused(element)) {
                setFocusedElement(null);
            }
        });

        addEventHandler(GuiEvent.DownEvent.class, event -> {
            setDraggedElement(mousedOverElement, event.getButton());
            setFocusedElement(mousedOverElement);
        });

        addEventHandler(GuiEvent.UpEvent.class, event ->
                setDraggedElement(null));
    }

    @Override
    public IWindowElement getWindow() {
        return this;
    }

    @Override
    public IGuiElement setParent(@Nullable IGuiElement parent) {
        return this;
    }

    public void init(int guiLeft, int guiTop) {
        setLocation(guiLeft, guiTop);
    }

    @Nullable
    @Override
    public IGuiElement getDraggedElement() {
        return draggedElement;
    }

    public void setDraggedElement(@Nullable IGuiElement element) {
        setDraggedElement(element, -1);
    }

    public void setDraggedElement(
            @Nullable IGuiElement element,
            int button) {
        if (draggedElement == element) {
            return;
        }

        if (draggedElement != null) {
            postEvent(
                    new ElementEvent.EndDrag(draggedElement),
                    GuiEventDestination.ALL);
        }

        draggedElement = element;

        if (draggedElement != null) {
            postEvent(
                    new ElementEvent.StartDrag(draggedElement, button),
                    GuiEventDestination.ALL);
        }
    }

    @Nullable
    @Override
    public IGuiElement getMousedOverElement() {
        return mousedOverElement;
    }

    public void setMousedOverElement(
            @Nullable IGuiElement element) {
        if (mousedOverElement == element) {
            return;
        }

        if (mousedOverElement != null) {
            postEvent(
                    new ElementEvent.EndMouseOver(mousedOverElement),
                    GuiEventDestination.ALL);
        }

        mousedOverElement = element;

        if (mousedOverElement != null) {
            postEvent(
                    new ElementEvent.StartMouseOver(mousedOverElement),
                    GuiEventDestination.ALL);
        }
    }

    @Nullable
    @Override
    public IGuiElement getFocusedElement() {
        return focusedElement;
    }

    public void setFocusedElement(@Nullable IGuiElement element) {
        IGuiElement newElement = element;

        if (focusedElement == newElement) {
            return;
        }

        if (newElement != null && !newElement.canFocus()) {
            newElement = null;
        }

        if (focusedElement != null) {
            postEvent(
                    new ElementEvent.LoseFocus(focusedElement),
                    GuiEventDestination.ALL);
        }

        focusedElement = newElement;

        if (focusedElement != null) {
            postEvent(
                    new ElementEvent.GainFocus(focusedElement),
                    GuiEventDestination.ALL);
        }
    }

    @Override
    public boolean isMouseOver(IGuiElement element) {
        return mousedOverElement == element;
    }

    @Override
    public boolean isDragged(IGuiElement element) {
        return draggedElement == element;
    }

    @Override
    public boolean isFocused(IGuiElement element) {
        return focusedElement == element;
    }

    @Override
    public void updateClient() {
        if (!isVisible()) {
            return;
        }

        updateWindow();
        onUpdateClient();

        for (IGuiElement element : getElements()) {
            element.updateClient();
        }
    }

    protected void updateWindow() {
        setMousedOverElement(calculateMousedOverElement());

        if (focusedElement != null
                && (!focusedElement.isVisible()
                || !focusedElement.isEnabled())) {
            setFocusedElement(null);
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (!minecraft.mouseHandler.isLeftPressed()
                && draggedElement != null) {
            setDraggedElement(null);
        }
    }

    @Nullable
    private IGuiElement calculateMousedOverElement() {
        Deque<IGuiElement> elements = calculateMousedOverElements();

        while (!elements.isEmpty()) {
            IGuiElement element = elements.removeFirst();

            if (element.isEnabled()
                    && element.isVisible()
                    && element.canMouseOver()) {
                return element;
            }
        }

        return null;
    }

    private Deque<IGuiElement> calculateMousedOverElements() {
        Deque<IGuiElement> elements = new ArrayDeque<>();

        for (IGuiElement element : getQueuedElements(this)) {
            if (element.isMouseOver()) {
                elements.addLast(element);
            }
        }

        return elements;
    }

    private Collection<IGuiElement> getQueuedElements(
            IGuiElement element) {
        List<IGuiElement> elements = new ArrayList<>();

        if (element instanceof IElementGroup group) {
            boolean addChildren = true;

            if (element.isCropped()) {
                int relativeMouseX = getRelativeMouseX(element);
                int relativeMouseY = getRelativeMouseY(element);

                IGuiElement cropElement = element.getCropElement() != null
                        ? element.getCropElement()
                        : this;

                int cropX = cropElement.getAbsoluteX()
                        - element.getAbsoluteX();
                int cropY = cropElement.getAbsoluteY()
                        - element.getAbsoluteY();

                addChildren = relativeMouseX >= cropX
                        && relativeMouseY >= cropY
                        && relativeMouseX <= cropX + element.getCropWidth()
                        && relativeMouseY <= cropY + element.getCropHeight();
            }

            if (addChildren) {
                ListIterator<IGuiElement> iterator =
                        group.getElements().listIterator(
                                group.getElements().size());

                while (iterator.hasPrevious()) {
                    IGuiElement child = iterator.previous();
                    elements.addAll(getQueuedElements(child));
                }
            }
        }

        elements.add(element);
        return elements;
    }

    /**
     * Draws the tooltip for the currently hovered elements.
     * The caller supplies GuiGraphics from the active screen render pass.
     */
    public void drawTooltip(
            GuiGraphics graphics,
            int mouseX,
            int mouseY) {
        List<String> lines = getTooltip(mouseX, mouseY);

        if (lines.isEmpty()) {
            return;
        }

        List<Component> components = lines.stream()
                .<Component>map(Component::literal)
                .toList();

        graphics.renderComponentTooltip(
                getFontRenderer(),
                components,
                mouseX,
                mouseY);
    }

    @Override
    public List<String> getTooltip(int mouseX, int mouseY) {
        List<String> tooltip = new ArrayList<>();
        Deque<IGuiElement> elements = calculateMousedOverElements();

        while (!elements.isEmpty()) {
            IGuiElement element = elements.removeFirst();

            if (element.isEnabled()
                    && element.isVisible()
                    && element.hasTooltip()) {
                tooltip.addAll(element.getTooltip(
                        getRelativeMouseX(element),
                        getRelativeMouseY(element)));
            }
        }

        return tooltip;
    }

    public void setMousePosition(int mouseX, int mouseY) {
        float dx = mouseX - this.mouseX;
        float dy = mouseY - this.mouseY;

        if (dx != 0.0F || dy != 0.0F) {
            if (draggedElement != null) {
                postEvent(
                        new GuiEvent.DragEvent(draggedElement, dx, dy),
                        GuiEventDestination.ALL);
            } else {
                postEvent(
                        new GuiEvent.MoveEvent(this, dx, dy),
                        GuiEventDestination.ALL);
            }
        }

        if (mouseX != this.mouseX || mouseY != this.mouseY) {
            this.mouseX = mouseX;
            this.mouseY = mouseY;
            setMousedOverElement(calculateMousedOverElement());
        }
    }

    @Override
    public int getMouseX() {
        return mouseX;
    }

    @Override
    public int getMouseY() {
        return mouseY;
    }

    @Override
    public int getRelativeMouseX(@Nullable IGuiElement element) {
        return element == null
                ? mouseX
                : mouseX - element.getAbsoluteX();
    }

    @Override
    public int getRelativeMouseY(@Nullable IGuiElement element) {
        return element == null
                ? mouseY
                : mouseY - element.getAbsoluteY();
    }

    @Override
    public int getScreenWidth() {
        return gui.width;
    }

    @Override
    public int getScreenHeight() {
        return gui.height;
    }

    @Override
    public int getGuiLeft() {
        return gui.getGuiLeft();
    }

    @Override
    public int getGuiTop() {
        return gui.getGuiTop();
    }

    @Override
    public G getGui() {
        return gui;
    }

    @Override
    public int getGuiHeight() {
        return gui.getSizeY();
    }

    @Override
    public int getGuiWidth() {
        return gui.getSizeX();
    }

    @Override
    public TextureManager getTextureManager() {
        return Minecraft.getInstance().getTextureManager();
    }

    @Override
    public Font getFontRenderer() {
        return Minecraft.getInstance().font;
    }
}
