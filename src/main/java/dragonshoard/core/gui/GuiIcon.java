
package dragonshoard.core.gui;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dragonshoard.api.core.render.ISprite;
import dragonshoard.core.client.sprite.SpriteRaw;
import dragonshoard.core.gui.pos.GuiRectangle;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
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
        if (!(sprite instanceof SpriteRaw raw)) {
            throw new IllegalStateException(
                    "Cannot offset a sprite that is not SpriteRaw"
            );
        }

        return new GuiIcon(
                new SpriteRaw(
                        raw.location,
                        raw.uMin + u / textureSize,
                        raw.vMin + v / textureSize,
                        raw.width,
                        raw.height
                ),
                textureSize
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
                width,
                height
        ).contains(pos);
    }

    public DynamicTexture createDynamicTexture(int scale) {
        return new DynamicTexture(
                width * scale,
                height * scale,
                true
        );
    }

    @Override
    public void drawAt(double x, double y) {
        drawScaledInside(x, y, width, height);
    }

    @Override
    public void drawAt(GuiGraphics graphics, double x, double y) {
        drawScaledInside(graphics, x, y, width, height);
    }

    public void drawScaledInside(IGuiArea element) {
        drawScaledInside(
                element.getX(),
                element.getY(),
                element.getWidth(),
                element.getHeight()
        );
    }

    public void drawScaledInside(GuiGraphics graphics, IGuiArea element) {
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
                sprite,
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
                sprite,
                x,
                y,
                x + drawnWidth,
                y + drawnHeight
        );
    }

    public void drawCustomQuad(
            double x1, double y1,
            double x2, double y2,
            double x3, double y3,
            double x4, double y4
    ) {
        drawQuad(
                null,
                sprite,
                x1, y1, sprite.getInterpU(0), sprite.getInterpV(1),
                x2, y2, sprite.getInterpU(1), sprite.getInterpV(1),
                x3, y3, sprite.getInterpU(1), sprite.getInterpV(0),
                x4, y4, sprite.getInterpU(0), sprite.getInterpV(0)
        );
    }

    public void drawCustomQuad(
            GuiGraphics graphics,
            double x1, double y1,
            double x2, double y2,
            double x3, double y3,
            double x4, double y4
    ) {
        drawQuad(
                graphics,
                sprite,
                x1, y1, sprite.getInterpU(0), sprite.getInterpV(1),
                x2, y2, sprite.getInterpU(1), sprite.getInterpV(1),
                x3, y3, sprite.getInterpU(1), sprite.getInterpV(0),
                x4, y4, sprite.getInterpU(0), sprite.getInterpV(0)
        );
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
        displayWidth = Math.min(width, displayWidth);
        displayHeight = Math.min(height, displayHeight);

        if (displayWidth <= 0 || displayHeight <= 0
                || width <= 0 || height <= 0) {
            return;
        }

        double uMin = sprite.getInterpU(0);
        double vMin = sprite.getInterpV(0);
        double uMax = sprite.getInterpU(displayWidth / width);
        double vMax = sprite.getInterpV(displayHeight / height);

        drawQuad(
                graphics,
                sprite,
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
        drawQuad(
                null,
                sprite,
                xMin, yMax, sprite.getInterpU(0), sprite.getInterpV(1),
                xMax, yMax, sprite.getInterpU(1), sprite.getInterpV(1),
                xMax, yMin, sprite.getInterpU(1), sprite.getInterpV(0),
                xMin, yMin, sprite.getInterpU(0), sprite.getInterpV(0)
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
        drawQuad(
                graphics,
                sprite,
                xMin, yMax, sprite.getInterpU(0), sprite.getInterpV(1),
                xMax, yMax, sprite.getInterpU(1), sprite.getInterpV(1),
                xMax, yMin, sprite.getInterpU(1), sprite.getInterpV(0),
                xMin, yMin, sprite.getInterpU(0), sprite.getInterpV(0)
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
                    "GuiIcon rendering requires SpriteRaw"
            );
        }

        if (graphics == null) {
            throw new IllegalStateException(
                    "GuiIcon requires GuiGraphics for rendering"
            );
        }

        var pose = graphics.pose().last().pose();
        VertexConsumer buffer = graphics.bufferSource()
                .getBuffer(RenderType.text(raw.location));

        buffer.vertex(pose, (float) x1, (float) y1, 0)
                .color(255, 255, 255, 255)
                .uv((float) u1, (float) v1)
                .uv2(0, 240)
                .endVertex();

        buffer.vertex(pose, (float) x2, (float) y2, 0)
                .color(255, 255, 255, 255)
                .uv((float) u2, (float) v2)
                .uv2(0, 240)
                .endVertex();

        buffer.vertex(pose, (float) x3, (float) y3, 0)
                .color(255, 255, 255, 255)
                .uv((float) u3, (float) v3)
                .uv2(0, 240)
                .endVertex();

        buffer.vertex(pose, (float) x4, (float) y4, 0)
                .color(255, 255, 255, 255)
                .uv((float) u4, (float) v4)
                .uv2(0, 240)
                .endVertex();

        graphics.flush();
    }
}
