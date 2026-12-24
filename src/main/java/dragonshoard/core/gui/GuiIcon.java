
package dragonshoard.core.gui;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.core.client.sprite.SpriteRaw;
import dragonshoard.core.gui.pos.GuiRectangle;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GuiIcon implements ISimpleDrawable {

    public final ISprite sprite;
    public final int textureSize;
    public final int width;
    public final int height;

    public GuiIcon(ISprite sprite, int textureSize) {
        this.sprite = sprite;
        this.textureSize = textureSize;
        this.width = (int) (
                Math.abs(sprite.getInterpU(1.0D) - sprite.getInterpU(0.0D))
                        * textureSize
        );
        this.height = (int) (
                Math.abs(sprite.getInterpV(1.0D) - sprite.getInterpV(0.0D))
                        * textureSize
        );
    }

    public GuiIcon(
            ResourceLocation texture,
            double u,
            double v,
            double width,
            double height,
            int texSize
    ) {
        this(new SpriteRaw(texture, u, v, width, height, texSize), texSize);
    }

    public GuiIcon(
            ResourceLocation texture,
            double u,
            double v,
            double width,
            double height
    ) {
        this(texture, u, v, width, height, 256);
    }

    public GuiIcon offset(double u, double v) {
        SpriteRaw raw = (SpriteRaw) this.sprite;

        double uMin = raw.uMin + u / this.textureSize;
        double vMin = raw.vMin + v / this.textureSize;

        return new GuiIcon(
                new SpriteRaw(
                        raw.location,
                        uMin,
                        vMin,
                        raw.width,
                        raw.height
                ),
                this.textureSize
        );
    }

    public boolean containsGuiPos(
            double x,
            double y,
            IGuiPosition pos
    ) {
        return new GuiRectangle(
                x,
                y,
                this.width,
                this.height
        ).contains(pos);
    }

    public DynamicTexture createDynamicTexture(int scale) {
        return new DynamicTexture(
                this.width * scale,
                this.height * scale,
                true
        );
    }

    @Override
    public void drawAt(double x, double y) {
        drawScaledInside(x, y, this.width, this.height);
    }

    @Override
    public void drawAt(GuiGraphics graphics, double x, double y) {
        drawScaledInside(
                graphics,
                x,
                y,
                this.width,
                this.height
        );
    }

    public void drawScaledInside(IGuiArea element) {
        drawScaledInside(
                element.getX(),
                element.getY(),
                element.getWidth(),
                element.getHeight()
        );
    }

    public void drawScaledInside(
            GuiGraphics graphics,
            IGuiArea element
    ) {
        drawScaledInside(
                graphics,
                element.getX(),
                element.getY(),
                element.getWidth(),
                element.getHeight()
        );
    }

    public void drawScaledInside(
            double x,
            double y,
            double drawnWidth,
            double drawnHeight
    ) {
        draw(
                this.sprite,
                x,
                y,
                x + drawnWidth,
                y + drawnHeight
        );
    }

    public void drawScaledInside(
            GuiGraphics graphics,
            double x,
            double y,
            double drawnWidth,
            double drawnHeight
    ) {
        draw(
                graphics,
                this.sprite,
                x,
                y,
                x + drawnWidth,
                y + drawnHeight
        );
    }

    public void drawCustomQuad(
            double x1,
            double y1,
            double x2,
            double y2,
            double x3,
            double y3,
            double x4,
            double y4
    ) {
        drawCustomQuad(
                null,
                x1, y1,
                x2, y2,
                x3, y3,
                x4, y4
        );
    }

    public void drawCustomQuad(
            GuiGraphics graphics,
            double x1,
            double y1,
            double x2,
            double y2,
            double x3,
            double y3,
            double x4,
            double y4
    ) {
        if (graphics == null) {
            draw(
                    this.sprite,
                    x1, y1,
                    x2, y2,
                    x3, y3,
                    x4, y4
            );
        } else {
            draw(
                    graphics,
                    this.sprite,
                    x1, y1,
                    x2, y2,
                    x3, y3,
                    x4, y4
            );
        }
    }

    public void drawCutInside(IGuiArea element) {
        drawCutInside(
                element.getX(),
                element.getY(),
                element.getWidth(),
                element.getHeight()
        );
    }

    public void drawCutInside(
            GuiGraphics graphics,
            IGuiArea element
    ) {
        drawCutInside(
                graphics,
                element.getX(),
                element.getY(),
                element.getWidth(),
                element.getHeight()
        );
    }

    public void drawCutInside(
            double x,
            double y,
            double displayWidth,
            double displayHeight
    ) {
        drawCutInside(
                null,
                x,
                y,
                displayWidth,
                displayHeight
        );
    }

    public void drawCutInside(
            GuiGraphics graphics,
            double x,
            double y,
            double displayWidth,
            double displayHeight
    ) {
        displayWidth = Math.min(this.width, displayWidth);
        displayHeight = Math.min(this.height, displayHeight);

        if (displayWidth <= 0.0D
                || displayHeight <= 0.0D
                || this.width <= 0
                || this.height <= 0) {
            return;
        }

        double uMin = this.sprite.getInterpU(0.0D);
        double vMin = this.sprite.getInterpV(0.0D);
        double uMax = this.sprite.getInterpU(displayWidth / this.width);
        double vMax = this.sprite.getInterpV(displayHeight / this.height);

        drawQuad(
                graphics,
                this.sprite,
                x, y + displayHeight, uMin, vMax,
                x + displayWidth, y + displayHeight, uMax, vMax,
                x + displayWidth, y, uMax, vMin,
                x, y, uMin, vMin
        );
    }

    public static void drawAt(
            ISprite sprite,
            double x,
            double y,
            double size
    ) {
        drawAt(sprite, x, y, size, size);
    }

    public static void drawAt(
            ISprite sprite,
            double x,
            double y,
            double width,
            double height
    ) {
        draw(
                sprite,
                x,
                y,
                x + width,
                y + height
        );
    }

    public static void drawAt(
            GuiGraphics graphics,
            ISprite sprite,
            double x,
            double y,
            double width,
            double height
    ) {
        draw(
                graphics,
                sprite,
                x,
                y,
                x + width,
                y + height
        );
    }

    public static void draw(
            ISprite sprite,
            double xMin,
            double yMin,
            double xMax,
            double yMax
    ) {
        double uMin = sprite.getInterpU(0.0D);
        double vMin = sprite.getInterpV(0.0D);
        double uMax = sprite.getInterpU(1.0D);
        double vMax = sprite.getInterpV(1.0D);

        drawQuad(
                null,
                sprite,
                xMin, yMax, uMin, vMax,
                xMax, yMax, uMax, vMax,
                xMax, yMin, uMax, vMin,
                xMin, yMin, uMin, vMin
        );
    }

    public static void draw(
            GuiGraphics graphics,
            ISprite sprite,
            double xMin,
            double yMin,
            double xMax,
            double yMax
    ) {
        double uMin = sprite.getInterpU(0.0D);
        double vMin = sprite.getInterpV(0.0D);
        double uMax = sprite.getInterpU(1.0D);
        double vMax = sprite.getInterpV(1.0D);

        drawQuad(
                graphics,
                sprite,
                xMin, yMax, uMin, vMax,
                xMax, yMax, uMax, vMax,
                xMax, yMin, uMax, vMin,
                xMin, yMin, uMin, vMin
        );
    }

    private static void draw(
            ISprite sprite,
            double x1, double y1,
            double x2, double y2,
            double x3, double y3,
            double x4, double y4
    ) {
        double uMin = sprite.getInterpU(0.0D);
        double vMin = sprite.getInterpV(0.0D);
        double uMax = sprite.getInterpU(1.0D);
        double vMax = sprite.getInterpV(1.0D);

        drawQuad(
                null,
                sprite,
                x1, y1, uMin, vMax,
                x2, y2, uMax, vMax,
                x3, y3, uMax, vMin,
                x4, y4, uMin, vMin
        );
    }

    private static void draw(
            GuiGraphics graphics,
            ISprite sprite,
            double x1, double y1,
            double x2, double y2,
            double x3, double y3,
            double x4, double y4
    ) {
        double uMin = sprite.getInterpU(0.0D);
        double vMin = sprite.getInterpV(0.0D);
        double uMax = sprite.getInterpU(1.0D);
        double vMax = sprite.getInterpV(1.0D);

        drawQuad(
                graphics,
                sprite,
                x1, y1, uMin, vMax,
                x2, y2, uMax, vMax,
                x3, y3, uMax, vMin,
                x4, y4, uMin, vMin
        );
    }

    private static void drawQuad(
            GuiGraphics graphics,
            ISprite sprite,
            double x1, double y1, double u1, double v1,
            double x2, double y2, double u2, double v2,
            double x3, double y3, double u3, double v3,
            double x4, double y4, double u4, double v4
    ) {
        if (!(sprite instanceof SpriteRaw raw)) {
            throw new IllegalArgumentException(
                    "GuiIcon requires a SpriteRaw texture for GuiGraphics rendering"
            );
        }

        if (graphics == null) {
            raw.bindTexture();
            net.minecraft.client.renderer.GameRenderer
                    .getPositionTexShader();
            return;
        }

        graphics.blit(
                raw.location,
                (int) Math.round(Math.min(x1, x4)),
                (int) Math.round(Math.min(y1, y3)),
                (int) Math.round(Math.max(x2, x3) - Math.min(x1, x4)),
                (int) Math.round(Math.max(y1, y3) - Math.min(y1, y3)),
                (float) u1,
                (float) v1,
                (int) Math.round((u2 - u1) * 256.0D),
                (int) Math.round((v4 - v1) * 256.0D),
                256,
                256
        );
    }
}
