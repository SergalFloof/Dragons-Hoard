package dragonshoard.forestry.core.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Drawable {
    // Position on the texture.
    public final int u;
    public final int v;

    // Source rectangle size.
    public final int uWidth;
    public final int vHeight;

    // Texture.
    public final ResourceLocation textureLocation;

    // Full texture size.
    private final int textureWidth;
    private final int textureHeight;

    public Drawable(ResourceLocation textureLocation, int u, int v, int uWidth, int vHeight) {
        this(textureLocation, u, v, uWidth, vHeight, 256, 256);
    }

    public Drawable(
            ResourceLocation textureLocation,
            int u,
            int v,
            int uWidth,
            int vHeight,
            int textureWidth,
            int textureHeight) {
        this.u = u;
        this.v = v;
        this.uWidth = uWidth;
        this.vHeight = vHeight;
        this.textureLocation = textureLocation;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
    }

    public void draw(GuiGraphics graphics, int x, int y) {
        draw(graphics, x, y, uWidth, vHeight);
    }

    public void draw(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.blit(
                textureLocation,
                x,
                y,
                width,
                height,
                (float) u,
                (float) v,
                uWidth,
                vHeight,
                textureWidth,
                textureHeight);
    }
}
