package dragonshoard.computers.client.gui;

import java.util.Arrays;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import dragonshoard.computers.core.terminal.TextBuffer;
import dragonshoard.computers.shared.util.Palette;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

public class FixedWidthFontRenderer
{
    private static final ResourceLocation font =
        new ResourceLocation("dragons_computers", "textures/gui/term_font.png");

    public static final ResourceLocation background =
        new ResourceLocation("dragons_computers", "textures/gui/term_background.png");

    public static final int FONT_HEIGHT = 9;
    public static final int FONT_WIDTH = 6;

    /**
     * Minecraft's text render type provides the correct shader, texture,
     * blending and lightmap setup for the ComputerCraft font atlas.
     */
    public static final RenderType PRINTOUT_TEXT = RenderType.textSeeThrough(font);

    public FixedWidthFontRenderer(TextureManager textureManager)
    {
    }

    private static void greyscaleify(double[] rgb)
    {
        double grey = (rgb[0] + rgb[1] + rgb[2]) / 3.0;
        Arrays.fill(rgb, grey);
    }

    private int getColour(Palette palette, int colour, boolean greyscale)
    {
        // ComputerCraft terminal colour indices run opposite to the palette enum.
        double[] rgb = palette.getColour(15 - colour).clone();

        if (greyscale)
        {
            greyscaleify(rgb);
        }

        int red = (int)(rgb[0] * 255.0);
        int green = (int)(rgb[1] * 255.0);
        int blue = (int)(rgb[2] * 255.0);

        return 0xFF000000 |
            (red << 16) |
            (green << 8) |
            blue;
    }

    /**
     * Printout colour data already uses palette enum indices, unlike terminal
     * character colour indices.
     */
    private int getPrintoutColour(Palette palette, int colour)
    {
        double[] rgb = palette.getColour(colour).clone();

        int red = (int)(rgb[0] * 255.0);
        int green = (int)(rgb[1] * 255.0);
        int blue = (int)(rgb[2] * 255.0);

        return 0xFF000000 |
            (red << 16) |
            (green << 8) |
            blue;
    }

    private void drawTexturedQuad(
        PoseStack poseStack,
        int x,
        int y,
        int width,
        int height,
        float u0,
        float v0,
        float u1,
        float v1,
        int colour
    )
    {
        float red = ((colour >> 16) & 255) / 255.0F;
        float green = ((colour >> 8) & 255) / 255.0F;
        float blue = (colour & 255) / 255.0F;
        float alpha = ((colour >> 24) & 255) / 255.0F;

        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, font);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        BufferBuilder buffer = Tesselator.getInstance().getBuilder();

        buffer.begin(
            VertexFormat.Mode.QUADS,
            DefaultVertexFormat.POSITION_TEX_COLOR
        );

        var matrix = poseStack.last().pose();

        buffer.vertex(matrix, x, y + height, 0.0F)
            .uv(u0, v1)
            .color(red, green, blue, alpha)
            .endVertex();

        buffer.vertex(matrix, x + width, y + height, 0.0F)
            .uv(u1, v1)
            .color(red, green, blue, alpha)
            .endVertex();

        buffer.vertex(matrix, x + width, y, 0.0F)
            .uv(u1, v0)
            .color(red, green, blue, alpha)
            .endVertex();

        buffer.vertex(matrix, x, y, 0.0F)
            .uv(u0, v0)
            .color(red, green, blue, alpha)
            .endVertex();

        BufferUploader.drawWithShader(buffer.end());

        RenderSystem.disableBlend();
    }

    public void drawRect(
        PoseStack poseStack,
        int x,
        int y,
        int width,
        int height,
        int colour
    )
    {
        float red = ((colour >> 16) & 255) / 255.0F;
        float green = ((colour >> 8) & 255) / 255.0F;
        float blue = (colour & 255) / 255.0F;
        float alpha = ((colour >> 24) & 255) / 255.0F;

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        BufferBuilder buffer = Tesselator.getInstance().getBuilder();

        buffer.begin(
            VertexFormat.Mode.QUADS,
            DefaultVertexFormat.POSITION_COLOR
        );

        var matrix = poseStack.last().pose();

        buffer.vertex(matrix, x, y + height, 0.0F)
            .color(red, green, blue, alpha)
            .endVertex();

        buffer.vertex(matrix, x + width, y + height, 0.0F)
            .color(red, green, blue, alpha)
            .endVertex();

        buffer.vertex(matrix, x + width, y, 0.0F)
            .color(red, green, blue, alpha)
            .endVertex();

        buffer.vertex(matrix, x, y, 0.0F)
            .color(red, green, blue, alpha)
            .endVertex();

        BufferUploader.drawWithShader(buffer.end());

        RenderSystem.disableBlend();
    }

    private void drawChar(
        PoseStack poseStack,
        int x,
        int y,
        int index,
        int colour,
        Palette palette,
        boolean greyscale
    )
    {
        int column = index % 16;
        int row = index / 16;

        int xStart = 1 + column * (FONT_WIDTH + 2);
        int yStart = 1 + row * (FONT_HEIGHT + 2);

        double[] rgb = palette.getColour(15 - colour).clone();

        if (greyscale)
        {
            greyscaleify(rgb);
        }

        int red = (int)(rgb[0] * 255.0);
        int green = (int)(rgb[1] * 255.0);
        int blue = (int)(rgb[2] * 255.0);

        int tint = 0xFF000000 |
            (red << 16) |
            (green << 8) |
            blue;

        drawTexturedQuad(
            poseStack,
            x,
            y,
            FONT_WIDTH,
            FONT_HEIGHT,
            xStart / 256.0F,
            yStart / 256.0F,
            (xStart + FONT_WIDTH) / 256.0F,
            (yStart + FONT_HEIGHT) / 256.0F,
            tint
        );
    }

    private void drawQuad(
        PoseStack poseStack,
        int x,
        int y,
        int colour,
        int width,
        Palette palette,
        boolean greyscale
    )
    {
        drawRect(
            poseStack,
            x,
            y,
            width,
            FONT_HEIGHT,
            getColour(palette, colour, greyscale)
        );
    }

    private boolean isGreyScale(int colour)
    {
        return colour == 0 || colour == 15 || colour == 7 || colour == 8;
    }

    public void drawStringBackgroundPart(
        PoseStack poseStack,
        int x,
        int y,
        TextBuffer backgroundColour,
        double leftMarginSize,
        double rightMarginSize,
        boolean greyScale,
        Palette palette
    )
    {
        if (backgroundColour == null || backgroundColour.length() == 0)
        {
            return;
        }

        if (leftMarginSize > 0.0)
        {
            int colour = "0123456789abcdef".indexOf(
                backgroundColour.charAt(0)
            );

            if (colour < 0 || (greyScale && !isGreyScale(colour)))
            {
                colour = 15;
            }

            drawQuad(
                poseStack,
                x - (int)leftMarginSize,
                y,
                colour,
                (int)leftMarginSize,
                palette,
                greyScale
            );
        }

        if (rightMarginSize > 0.0)
        {
            int colour = "0123456789abcdef".indexOf(
                backgroundColour.charAt(backgroundColour.length() - 1)
            );

            if (colour < 0 || (greyScale && !isGreyScale(colour)))
            {
                colour = 15;
            }

            drawQuad(
                poseStack,
                x + backgroundColour.length() * FONT_WIDTH,
                y,
                colour,
                (int)rightMarginSize,
                palette,
                greyScale
            );
        }

        for (int i = 0; i < backgroundColour.length(); i++)
        {
            int colour = "0123456789abcdef".indexOf(
                backgroundColour.charAt(i)
            );

            if (colour < 0 || (greyScale && !isGreyScale(colour)))
            {
                colour = 15;
            }

            drawQuad(
                poseStack,
                x + i * FONT_WIDTH,
                y,
                colour,
                FONT_WIDTH,
                palette,
                greyScale
            );
        }
    }

    public void drawStringTextPart(
        PoseStack poseStack,
        int x,
        int y,
        TextBuffer text,
        TextBuffer textColour,
        boolean greyScale,
        Palette palette
    )
    {
        if (text == null || textColour == null)
        {
            return;
        }

        for (int i = 0; i < text.length(); i++)
        {
            int colour = "0123456789abcdef".indexOf(
                textColour.charAt(i)
            );

            if (colour < 0 || (greyScale && !isGreyScale(colour)))
            {
                colour = 0;
            }

            int index = text.charAt(i);

            if (index < 0 || index > 255)
            {
                index = '?';
            }

            drawChar(
                poseStack,
                x + i * FONT_WIDTH,
                y,
                index,
                colour,
                palette,
                greyScale
            );
        }
    }

    public void drawString(
        PoseStack poseStack,
        TextBuffer text,
        int x,
        int y,
        TextBuffer textColour,
        TextBuffer backgroundColour,
        double leftMarginSize,
        double rightMarginSize,
        boolean greyScale,
        Palette palette
    )
    {
        if (backgroundColour != null)
        {
            drawStringBackgroundPart(
                poseStack,
                x,
                y,
                backgroundColour,
                leftMarginSize,
                rightMarginSize,
                greyScale,
                palette
            );
        }

        if (text != null && textColour != null)
        {
            drawStringTextPart(
                poseStack,
                x,
                y,
                text,
                textColour,
                greyScale,
                palette
            );
        }
    }

    public int getStringWidth(String text)
    {
        return text == null ? 0 : text.length() * FONT_WIDTH;
    }

    public void bindFont()
    {
        RenderSystem.setShaderTexture(0, font);
    }
    
    /**
     * Draw printout glyphs using the ComputerCraft terminal font atlas.
     */
    public void drawString(
        VertexConsumer buffer,
        Matrix4f matrix,
        TextBuffer text,
        int x,
        int y,
        TextBuffer textColour,
        Palette palette,
        int light
    )
    {
        if (text == null || textColour == null)
        {
            return;
        }

        for (int i = 0; i < text.length(); i++)
        {
            int colour = "0123456789abcdef".indexOf(textColour.charAt(i));

            if (colour < 0)
            {
                colour = 0;
            }

            int index = text.charAt(i);

            if (index <= 0 || index == ' ')
            {
                continue;
            }

            if (index > 255)
            {
                index = '?';
            }

            int column = index % 16;
            int row = index / 16;
            int xStart = 1 + column * (FONT_WIDTH + 2);
            int yStart = 1 + row * (FONT_HEIGHT + 2);

            int tint = getPrintoutColour(palette, colour);
            int red = (tint >> 16) & 255;
            int green = (tint >> 8) & 255;
            int blue = tint & 255;

            float u0 = xStart / 256.0F;
            float v0 = yStart / 256.0F;
            float u1 = (xStart + FONT_WIDTH) / 256.0F;
            float v1 = (yStart + FONT_HEIGHT) / 256.0F;
            int charX = x + i * FONT_WIDTH;

            buffer.vertex(matrix, charX, y, 0.0F)
                .color(red, green, blue, 255)
                .uv(u0, v0)
                .uv2(light)
                .endVertex();

            buffer.vertex(matrix, charX, y + FONT_HEIGHT, 0.0F)
                .color(red, green, blue, 255)
                .uv(u0, v1)
                .uv2(light)
                .endVertex();

            buffer.vertex(matrix, charX + FONT_WIDTH, y + FONT_HEIGHT, 0.0F)
                .color(red, green, blue, 255)
                .uv(u1, v1)
                .uv2(light)
                .endVertex();

            buffer.vertex(matrix, charX + FONT_WIDTH, y, 0.0F)
                .color(red, green, blue, 255)
                .uv(u1, v0)
                .uv2(light)
                .endVertex();
        }
    }

    public void drawString(
    	    GuiGraphics graphics,
    	    TextBuffer text,
    	    int x,
    	    int y,
    	    TextBuffer textColour,
    	    TextBuffer backgroundColour,
    	    double leftMargin,
    	    double rightMargin,
    	    boolean greyscale,
    	    Palette palette
    	)
    	{
    	    PoseStack poseStack = graphics.pose();

    	    drawString(
    	        poseStack,
    	        text,
    	        x,
    	        y,
    	        textColour,
    	        backgroundColour,
    	        leftMargin,
    	        rightMargin,
    	        greyscale,
    	        palette
    	    );
    	}
}