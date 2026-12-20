
package dragonshoard.arboretum.core.gui.elements;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.gui.IWindowElement;
import dragonshoard.arboretum.core.gui.elements.layouts.ElementGroup;
import dragonshoard.arboretum.core.gui.widgets.IScrollable;
import dragonshoard.core.client.gui.Drawable;

@OnlyIn(Dist.CLIENT)
public class ScrollBarElement extends ElementGroup {
    private final GuiElement slider;

    private boolean isScrolling;
    private boolean wasClicked;
    private boolean vertical = false;
    private int currentValue;

    private final ElementGroup interactionField;
    private int initialMouseClick;

    @Nullable
    private IScrollable listener;

    private int minValue;
    private int maxValue;
    private int step;
    private boolean initialised = false;

    private boolean wasMouseDown;
    private double lastMouseX;
    private double lastMouseY;
    private double wheelRemainder;

    public ScrollBarElement(
            int xPos,
            int yPos,
            int width,
            int height,
            Drawable sliderTexture) {
        super(xPos, yPos, width, height);

        interactionField = add(new ElementGroup(0, 0, width, height));
        slider = interactionField.drawable(sliderTexture);
    }

    public ScrollBarElement(
            int xPos,
            int yPos,
            Drawable backgroundTexture,
            boolean hasBorder,
            Drawable sliderTexture) {
        super(
                xPos,
                yPos,
                backgroundTexture.uWidth,
                backgroundTexture.vHeight);

        int offset = hasBorder ? 1 : 0;

        interactionField = new ElementGroup(
                offset,
                offset,
                hasBorder ? width - 2 : width,
                hasBorder ? height - 2 : height);

        drawable(backgroundTexture);
        slider = interactionField.drawable(sliderTexture);
        add(interactionField);
    }

    public ScrollBarElement setVertical() {
        vertical = true;
        return this;
    }

    public ScrollBarElement setParameters(
            IScrollable listener,
            int minValue,
            int maxValue,
            int step) {
        this.listener = listener;
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.step = step;

        if (initialised) {
            setValue(currentValue);
        }

        return this;
    }

    @Override
    public boolean canMouseOver() {
        return true;
    }

    public int getValue() {
        return Mth.clamp(currentValue, minValue, maxValue);
    }

    public ScrollBarElement setValue(int value) {
        initialised = true;
        currentValue = Mth.clamp(value, minValue, maxValue);

        if (listener != null) {
            listener.onScroll(currentValue);
        }

        int trackLength = vertical
                ? interactionField.getWidth() - slider.width
                : interactionField.getHeight() - slider.height;

        int offset;

        if (currentValue >= maxValue) {
            offset = trackLength;
        } else if (currentValue <= minValue || maxValue <= minValue) {
            offset = 0;
        } else {
            offset = (int) (
                    ((float) (currentValue - minValue) / (maxValue - minValue))
                            * trackLength);
        }

        if (vertical) {
            slider.setXPosition(offset);
        } else {
            slider.setYPosition(offset);
        }

        return this;
    }

    @Override
    public void drawElement(int mouseX, int mouseY) {
        if (!isVisible()) {
            return;
        }

        IWindowElement window = getWindow();
        updateSlider(
                window.getRelativeMouseX(interactionField),
                window.getRelativeMouseY(interactionField));

        super.drawElement(mouseX, mouseY);
    }

    @Override
    public void drawElement(
            GuiGraphics graphics,
            int mouseX,
            int mouseY) {
        if (!isVisible()) {
            return;
        }

        IWindowElement window = getWindow();
        updateSlider(
                window.getRelativeMouseX(interactionField),
                window.getRelativeMouseY(interactionField));

        super.drawElement(graphics, mouseX, mouseY);
    }

    private void updateSlider(int mouseX, int mouseY) {
        Minecraft minecraft = Minecraft.getInstance();

        boolean mouseDown = minecraft.mouseHandler.isLeftPressed();

        if (listener == null || listener.isFocused(mouseX, mouseY)) {
            double wheel = wheelRemainder;
            wheelRemainder = 0.0D;

            if (wheel > 0.0D) {
                setValue(currentValue - step);
                return;
            } else if (wheel < 0.0D) {
                setValue(currentValue + step);
                return;
            }
        }

        int pos = vertical
                ? mouseX - interactionField.getX()
                : mouseY - interactionField.getY();

        if (!mouseDown && wasClicked) {
            wasClicked = false;
        }

        if (!mouseDown && isScrolling) {
            isScrolling = false;
        }

        if (isScrolling) {
            int range = maxValue - minValue;
            int trackLength = vertical
                    ? interactionField.getWidth() - slider.width
                    : interactionField.getHeight() - slider.height;

            if (trackLength <= 0 || range <= 0) {
                return;
            }

            float value = (float) (pos - initialMouseClick)
                    / trackLength * range;

            applyScrollValue(value, range);
        } else if (slider.isMouseOver()) {
            if (mouseDown) {
                isScrolling = true;
                initialMouseClick = vertical
                        ? pos - slider.getX()
                        : pos - slider.getY();
            }
        } else if (mouseDown && !wasClicked && isMouseOver()) {
            int range = maxValue - minValue;
            int trackLength = vertical
                    ? interactionField.getWidth() - slider.width
                    : interactionField.getHeight() - slider.height;

            if (trackLength <= 0 || range <= 0) {
                return;
            }

            float value = (
                    (float) pos
                            - (vertical ? slider.width : slider.height) / 2.0F)
                    / trackLength * range;

            applyScrollValue(value, range);
            wasClicked = true;
        }
    }

    private void applyScrollValue(float value, int range) {
        if (value < (float) step / 2.0F) {
            setValue(minValue);
        } else if (value > range - (float) step / 2.0F) {
            setValue(maxValue);
        } else {
            setValue(minValue + step * Math.round(value / step));
        }
    }

    /**
     * Call this from the owning screen's mouse-scroll handler.
     */
    public void onMouseScrolled(double delta) {
        wheelRemainder += delta;
    }
}
