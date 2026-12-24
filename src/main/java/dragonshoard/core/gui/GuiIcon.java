
package dragonshoard.core.gui;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.core.client.sprite.SpriteRaw;
import dragonshoard.core.gui.pos.GuiRectangle;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.renderer.GameRenderer;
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
        SpriteRaw raw = (SpriteRaw) sprite;

        double uMin = raw.uMin + u / textureSize;
        double vMin = raw.vMin + v / textureSize;

        return new GuiIcon(
                new SpriteRaw(
                        raw.location,
                        uMin,
                        vMin,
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
        return new DynamicTexture(width * scale, height * scale, true);
    }

    @Override
    public void drawAt(double x, double y) {
        drawScaledInside(x, y, width, height);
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
        double uMin = sprite.getInterpU(0.0D);
        double uMax = sprite.getInterpU(1.0D);
        double vMin = sprite.getInterpV(0.0D);
        double vMax = sprite.getInterpV(1.0D);

        drawTexturedQuad(
                sprite,
                x1, y1, uMin, vMax,
                x2, y2, uMax, vMax,
                x3, y3, uMax, vMin,
                x4, y4, uMin, vMin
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

        double uMin = sprite.getInterpU(0.0D);
        double vMin = sprite.getInterpV(0.0D);
        double uMax = sprite.getInterpU(displayWidth / width);
        double vMax = sprite.getInterpV(displayHeight / height);

        drawTexturedQuad(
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

        drawTexturedQuad(
                sprite,
                xMin, yMax, uMin, vMax,
                xMax, yMax, uMax, vMax,
                xMax, yMin, uMax, vMin,
                xMin, yMin, uMin, vMin
        );
    }

    private static void drawTexturedQuad(
            ISprite sprite,
            double x1, double y1, double u1, double v1,
            double x2, double y2, double u2, double v2,
            double x3, double y3, double u3, double v3,
            double x4, double y4, double u4, double v4
    ) {
        sprite.bindTexture();

        RenderSystem.setShader(GameRenderer::getPositionTexShader);

        Tesselator tessellator = Tesselator.getInstance();
        BufferBuilder buffer = tessellator.getBuilder();

        buffer.begin(
                VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION_TEX
        );

        vertex(buffer, x1, y1, u1, v1);
        vertex(buffer, x2, y2, u2, v2);
        vertex(buffer, x3, y3, u3, v3);
        vertex(buffer, x4, y4, u4, v4);

        BufferUploader.drawWithShader(buffer.end());
    }

    private static void vertex(
            BufferBuilder buffer,
            double x,
            double y,
            double u,
            double v
    ) {
        buffer.vertex(x, y, 0.0D)
                .uv((float) u, (float) v)
                .endVertex();
    }
}
