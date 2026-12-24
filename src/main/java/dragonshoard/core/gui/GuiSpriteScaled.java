
package dragonshoard.core.gui;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.core.gui.pos.GuiRectangle;
import dragonshoard.core.gui.pos.IGuiArea;

import net.minecraft.client.gui.GuiGraphics;

public class GuiSpriteScaled implements ISimpleDrawable {

    public final ISprite sprite;
    public final IGuiArea area;

    public GuiSpriteScaled(ISprite sprite, IGuiArea area) {
        this.sprite = sprite;
        this.area = area;
    }

    public GuiSpriteScaled(
            ISprite sprite,
            double width,
            double height
    ) {
        this(sprite, new GuiRectangle(width, height));
    }

    @Override
    public void drawAt(double x, double y) {
        x += this.area.getX();
        y += this.area.getY();

        GuiIcon.draw(
                this.sprite,
                x,
                y,
                x + this.area.getWidth(),
                y + this.area.getHeight()
        );
    }

    @Override
    public void drawAt(
            GuiGraphics graphics,
            double x,
            double y
    ) {
        x += this.area.getX();
        y += this.area.getY();

        GuiIcon.draw(
                graphics,
                this.sprite,
                x,
                y,
                x + this.area.getWidth(),
                y + this.area.getHeight()
        );
    }
}
