
package dragonshoard.forestry.core.gui.widgets;

import javax.annotation.Nullable;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.core.gui.Drawable;

@OnlyIn(Dist.CLIENT)
public class WidgetScrollBar extends Widget {
    @Nullable
    private Drawable background;

    private final WidgetSlider slider;
    private boolean visible;

    private int minValue;
    private int maxValue;
    private int step;

    private int currentValue;

    @Nullable
    private IScrollable listener;

    private boolean isScrolling;
    private boolean wasClicked;

    private int initialMouseClickY;

    public WidgetScrollBar(
            WidgetManager manager,
            int xPos,
            int yPos,
            int width,
            int height,
            Drawable sliderTexture
    ) {
        super(manager, xPos, yPos);

        this.background = null;
        this.width = width;
        this.height = height;

        this.isScrolling = false;
        this.wasClicked = false;
        this.visible = true;
        this.slider = new WidgetSlider(manager, xPos, yPos, sliderTexture);
    }

    public WidgetScrollBar(
            WidgetManager manager,
            int xPos,
            int yPos,
            Drawable backgroundTexture,
            boolean hasBorder,
            Drawable sliderTexture
    ) {
        super(manager, xPos, yPos);

        int offset = hasBorder ? 1 : 0;

        this.background = backgroundTexture;
        this.width = backgroundTexture.uWidth;
        this.height = backgroundTexture.vHeight;

        this.isScrolling = false;
        this.wasClicked = false;
        this.visible = true;
        this.slider = new WidgetSlider(
                manager,
                xPos + offset,
                yPos + offset,
                sliderTexture
        );
    }

    public void setParameters(
            IScrollable listener,
            int minValue,
            int maxValue,
            int step
    ) {
        this.listener = listener;
        this.minValue = minValue;
        this.maxValue = Math.max(minValue, maxValue);
        this.step = Math.max(1, step);

        setValue(currentValue);
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isVisible() {
        return visible;
    }

    public int getValue() {
        return Mth.clamp(currentValue, minValue, maxValue);
    }

    public int setValue(int value) {
        currentValue = Mth.clamp(value, minValue, maxValue);

        if (listener != null) {
            listener.onScroll(currentValue);
        }

        int travel = Math.max(0, height - slider.height);
        int offset;

        if (currentValue >= maxValue) {
            offset = travel;
        } else if (currentValue <= minValue || maxValue == minValue) {
            offset = 0;
        } else {
            offset = (int) (
                    ((float) (currentValue - minValue) / (maxValue - minValue))
                            * travel
            );
        }

        slider.setOffset(0, offset);
        return currentValue;
    }

    @Override
    public void draw(GuiGraphics graphics, int startX, int startY) {
        if (!isVisible()) {
            return;
        }

        if (background != null) {
            background.draw(graphics, startX + xPos, startY + yPos);
        }

        slider.draw(graphics, startX, startY);
    }

    @Override
    public void update(int mouseX, int mouseY) {
        if (!isVisible()) {
            return;
        }

        /*
         * Mouse-button and mouse-wheel handling must be supplied by the
         * modern GUI event path. The legacy LWJGL Mouse polling calls have
         * intentionally been removed.
         *
         * Dragging and click-to-position behavior are handled by
         * handleMouseClick/handleMouseMove/handleMouseRelease where the
         * GUI manager forwards those events.
         */
        if (isScrolling) {
            int travel = height - slider.height;
            if (travel <= 0) {
                setValue(minValue);
                return;
            }

            int y = mouseY - yPos;
            float range = maxValue - minValue;
            float value = (float) (y - initialMouseClickY) / travel * range;

            if (value < step / 2.0F) {
                setValue(minValue);
            } else if (value > range - step / 2.0F) {
                setValue(maxValue);
            } else {
                setValue(minValue + step * Math.round(value / step));
            }
        }
    }

    @Override
    public void handleMouseClick(int mouseX, int mouseY, int mouseButton) {
        if (!visible || mouseButton != 0) {
            return;
        }

        int localY = mouseY - yPos;

        if (slider.isMouseOver(mouseX, mouseY)) {
            isScrolling = true;
            initialMouseClickY = localY - slider.getYOffset();
            wasClicked = true;
        } else if (isMouseOver(mouseX, mouseY)) {
            int travel = height - slider.height;
            if (travel <= 0 || maxValue == minValue) {
                setValue(minValue);
                return;
            }

            float range = maxValue - minValue;
            float value = (float) (localY - slider.height / 2.0F) / travel * range;

            if (value < step / 2.0F) {
                setValue(minValue);
            } else if (value > range - step / 2.0F) {
                setValue(maxValue);
            } else {
                setValue(minValue + step * Math.round(value / step));
            }

            wasClicked = true;
            isScrolling = true;
            initialMouseClickY = localY - slider.getYOffset();
        }
    }

    @Override
    public boolean handleMouseRelease(int mouseX, int mouseY, int eventType) {
        if (eventType == 0) {
            isScrolling = false;
            wasClicked = false;
        }
        return false;
    }
}
