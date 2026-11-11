
package dragonshoard.forestry.core.gui.widgets;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.core.gui.Drawable;

@OnlyIn(Dist.CLIENT)
public class WidgetSlider extends Widget {
    private final Drawable texture;

    private int xOffset;
    private int yOffset;

    public WidgetSlider(WidgetManager manager, int xPos, int yPos, Drawable texture) {
        super(manager, xPos, yPos);
        this.texture = texture;
        this.width = texture.uWidth;
        this.height = texture.vHeight;
    }

    public void setOffset(int xOffset, int yOffset) {
        this.xOffset = xOffset;
        this.yOffset = yOffset;
    }

    public int getXOffset() {
        return xOffset;
    }

    public int getYOffset() {
        return yOffset;
    }

    @Override
    public void draw(GuiGraphics graphics, int startX, int startY) {
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        texture.draw(graphics, startX + xPos + xOffset, startY + yPos + yOffset);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public boolean isMouseOver(int mouseX, int mouseY) {
        int absoluteX = this.xPos + xOffset;
        int absoluteY = this.yPos + yOffset;

        return mouseX >= absoluteX
                && mouseX <= absoluteX + this.width
                && mouseY >= absoluteY
                && mouseY <= absoluteY + this.height;
    }
}
