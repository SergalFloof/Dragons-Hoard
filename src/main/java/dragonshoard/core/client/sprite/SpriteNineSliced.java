
package dragonshoard.core.client.sprite;



import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.core.gui.pos.IGuiArea;
import net.minecraft.client.renderer.GameRenderer;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpriteNineSliced {

    public final ISprite sprite;

    public final double xMin;
    public final double yMin;
    public final double xMax;
    public final double yMax;

    public final double xScale;
    public final double yScale;

    public SpriteNineSliced(
            ISprite sprite,
            int xMin,
            int yMin,
            int xMax,
            int yMax,
            int textureSize
    ) {
        this(sprite, xMin, yMin, xMax, yMax, textureSize, textureSize);
    }

    public SpriteNineSliced(
            ISprite sprite,
            int xMin,
            int yMin,
            int xMax,
            int yMax,
            int xScale,
            int yScale
    ) {
        this.sprite = sprite;
        this.xMin = (double) xMin / xScale;
        this.yMin = (double) yMin / yScale;
        this.xMax = (double) xMax / xScale;
        this.yMax = (double) yMax / yScale;
        this.xScale = xScale;
        this.yScale = yScale;
    }

    public SpriteNineSliced(
            ISprite sprite,
            double xMin,
            double yMin,
            double xMax,
            double yMax,
            double scale
    ) {
        this(sprite, xMin, yMin, xMax, yMax, scale, scale);
    }

    public SpriteNineSliced(
            ISprite sprite,
            double xMin,
            double yMin,
            double xMax,
            double yMax,
            double xScale,
            double yScale
    ) {
        this.sprite = sprite;
        this.xMin = xMin;
        this.yMin = yMin;
        this.xMax = xMax;
        this.yMax = yMax;
        this.xScale = xScale;
        this.yScale = yScale;
    }

    public void draw(IGuiArea element) {
        draw(
                element.getX(),
                element.getY(),
                element.getWidth(),
                element.getHeight()
        );
    }

    public void draw(
            double x,
            double y,
            double width,
            double height
    ) {
        sprite.bindTexture();

        RenderSystem.setShader(GameRenderer::getPositionTexShader);

        double[] xa = {
                0.0D,
                xMin * xScale,
                width + (xMax - 1.0D) * xScale,
                width
        };

        double[] ya = {
                0.0D,
                yMin * yScale,
                height + (yMax - 1.0D) * yScale,
                height
        };

        double[] ua = {
                0.0D,
                xMin,
                xMax,
                1.0D
        };

        double[] va = {
                0.0D,
                yMin,
                yMax,
                1.0D
        };

        Tesselator tessellator = Tesselator.getInstance();
        BufferBuilder buffer = tessellator.getBuilder();

        buffer.begin(
                VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION_TEX
        );

        for (int xIndex = 0; xIndex < 3; xIndex++) {
            for (int yIndex = 0; yIndex < 3; yIndex++) {
                quad(
                        buffer,
                        x,
                        y,
                        xa,
                        ya,
                        ua,
                        va,
                        xIndex,
                        yIndex
                );
            }
        }

        BufferUploader.drawWithShader(buffer.end());
    }

    private void quad(
            BufferBuilder buffer,
            double offsetX,
            double offsetY,
            double[] x,
            double[] y,
            double[] u,
            double[] v,
            int xIndex,
            int yIndex
    ) {
        int xNext = xIndex + 1;
        int yNext = yIndex + 1;

        vertex(
                buffer,
                offsetX + x[xIndex],
                offsetY + y[yIndex],
                u[xIndex],
                v[yIndex]
        );

        vertex(
                buffer,
                offsetX + x[xIndex],
                offsetY + y[yNext],
                u[xIndex],
                v[yNext]
        );

        vertex(
                buffer,
                offsetX + x[xNext],
                offsetY + y[yNext],
                u[xNext],
                v[yNext]
        );

        vertex(
                buffer,
                offsetX + x[xNext],
                offsetY + y[yIndex],
                u[xNext],
                v[yIndex]
        );
    }

    private void vertex(
            BufferBuilder buffer,
            double x,
            double y,
            double texU,
            double texV
    ) {
        buffer.vertex(x, y, 0.0D)
                .uv(
                        (float) sprite.getInterpU(texU),
                        (float) sprite.getInterpV(texV)
                )
                .endVertex();
    }
}
