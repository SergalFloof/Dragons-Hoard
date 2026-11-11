
package dragonshoard.forestry.core.gui.elements;

import net.minecraft.client.gui.GuiGraphics;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.core.gui.Drawable;

@OnlyIn(Dist.CLIENT)
public class DrawableElement extends GuiElement {
    private final Drawable drawable;

    public DrawableElement(Drawable drawable) {
        this(0, 0, drawable);
    }

    public DrawableElement(int xPos, int yPos, Drawable drawable) {
        super(xPos, yPos, drawable.uWidth, drawable.vHeight);
        this.drawable = drawable;
    }

    public DrawableElement(int xPos, int yPos, int width, int height, Drawable drawable) {
        super(xPos, yPos, width, height);
        this.drawable = drawable;
    }

    @Override
    public void drawElement(int mouseX, int mouseY) {
        // Retained for compatibility with IGuiElement.
    }

    @Override
    public void drawElement(GuiGraphics graphics, int mouseX, int mouseY) {
        drawable.draw(graphics, 0, 0, width, height);
    }
}
