
package dragonshoard.arboretum.core.gui.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import dragonshoard.arboretum.api.core.gui.Alignment;
import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.IBorder;
import dragonshoard.arboretum.api.core.gui.IPoint;
import dragonshoard.arboretum.api.core.gui.ITexture;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.resource.stylesheet.IStyleSheet;
import dragonshoard.arboretum.core.gui.resource.stylesheet.StyleSheetManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.Objects;

@OnlyIn(Dist.CLIENT)
public class TextureRenderer {

    private IStyleSheet styleSheet;

    /**
     * Returns the GuiGraphics instance for the current GUI render pass.
     */
    private static GuiGraphics getGraphics() {
        return Objects.requireNonNull(
                RenderUtil.getGuiGraphics(),
                "TextureRenderer was called outside an active GUI render pass."
        );
    }

    /**
     * Draws a section of a texture using the 1.20.1 GuiGraphics API.
     *
     * The original Binnie textures use a 256x256 texture sheet.
     */
    private static void blit(
            ResourceLocation texture,
            int x,
            int y,
            int u,
            int v,
            int width,
            int height
    ) {
        if (width <= 0 || height <= 0) {
            return;
        }

        getGraphics().blit(
                texture,
                x,
                y,
                0,
                (float) u,
                (float) v,
                width,
                height,
                256,
                256
        );
    }

    /**
     * Renders a padded texture.
     *
     * The corners retain their original dimensions.
     * The edges and center are tiled to fill the target area.
     */
    private static void renderTexturePadded(
            ResourceLocation textureLocation,
            final IArea area,
            final IArea texture,
            final IBorder padding
    ) {
        int borderLeft = padding.getLeft();
        int borderRight = padding.getRight();
        int borderTop = padding.getTop();
        int borderBottom = padding.getBottom();

        final int posX = area.pos().xPos();
        final int posY = area.pos().yPos();

        final int width = area.size().xPos();
        final int height = area.size().yPos();

        final int textWidth = texture.width();
        final int textHeight = texture.height();

        final int u = texture.xPos();
        final int v = texture.yPos();

        if (width <= 0 || height <= 0) {
            return;
        }

        if (borderTop + borderBottom > height) {
            borderTop = height / 2;
            borderBottom = height - borderTop;
        }

        if (borderLeft + borderRight > width) {
            borderLeft = width / 2;
            borderRight = width - borderLeft;
        }

        // Top-left corner
        blit(
                textureLocation,
                posX,
                posY,
                u,
                v,
                borderLeft,
                borderTop
        );

        // Top-right corner
        blit(
                textureLocation,
                posX + width - borderRight,
                posY,
                u + textWidth - borderRight,
                v,
                borderRight,
                borderTop
        );

        // Bottom-left corner
        blit(
                textureLocation,
                posX,
                posY + height - borderBottom,
                u,
                v + textHeight - borderBottom,
                borderLeft,
                borderBottom
        );

        // Bottom-right corner
        blit(
                textureLocation,
                posX + width - borderRight,
                posY + height - borderBottom,
                u + textWidth - borderRight,
                v + textHeight - borderBottom,
                borderRight,
                borderBottom
        );

        // Top and bottom edges, including the center area.
        int texturingWidth;

        for (
                int currentXPos = borderLeft;
                currentXPos < width - borderRight;
                currentXPos += texturingWidth
        ) {
            final int distanceXRemaining =
                    width - borderRight - currentXPos;

            texturingWidth = textWidth - borderLeft - borderRight;

            if (texturingWidth > distanceXRemaining) {
                texturingWidth = distanceXRemaining;
            }

            if (texturingWidth <= 0) {
                break;
            }

            // Top edge
            blit(
                    textureLocation,
                    posX + currentXPos,
                    posY,
                    u + borderLeft,
                    v,
                    texturingWidth,
                    borderTop
            );

            // Bottom edge
            blit(
                    textureLocation,
                    posX + currentXPos,
                    posY + height - borderBottom,
                    u + borderLeft,
                    v + textHeight - borderBottom,
                    texturingWidth,
                    borderBottom
            );

            // Center area
            int texturingHeight;

            for (
                    int currentYPos = borderTop;
                    currentYPos < height - borderBottom;
                    currentYPos += texturingHeight
            ) {
                final int distanceYRemaining =
                        height - borderBottom - currentYPos;

                texturingHeight = textHeight - borderTop - borderBottom;

                if (texturingHeight > distanceYRemaining) {
                    texturingHeight = distanceYRemaining;
                }

                if (texturingHeight <= 0) {
                    break;
                }

                blit(
                        textureLocation,
                        posX + currentXPos,
                        posY + currentYPos,
                        u + borderLeft,
                        v + borderTop,
                        texturingWidth,
                        texturingHeight
                );
            }
        }

        // Left and right edges.
        int texturingHeight2;

        for (
                int currentYPos2 = borderTop;
                currentYPos2 < height - borderBottom;
                currentYPos2 += texturingHeight2
        ) {
            final int distanceYRemaining2 =
                    height - borderBottom - currentYPos2;

            texturingHeight2 = textHeight - borderTop - borderBottom;

            if (texturingHeight2 > distanceYRemaining2) {
                texturingHeight2 = distanceYRemaining2;
            }

            if (texturingHeight2 <= 0) {
                break;
            }

            // Left edge
            blit(
                    textureLocation,
                    posX,
                    posY + currentYPos2,
                    u,
                    v + borderTop,
                    borderLeft,
                    texturingHeight2
            );

            // Right edge
            blit(
                    textureLocation,
                    posX + width - borderRight,
                    posY + currentYPos2,
                    u + textWidth - borderRight,
                    v + borderTop,
                    borderRight,
                    texturingHeight2
            );
        }
    }

    public void setStyleSheet(IStyleSheet styleSheet) {
        this.styleSheet = styleSheet;
    }

    public final void preRender(
            final IWidget widget,
            int guiWidth,
            int guiHeight
    ) {
        GuiGraphics graphics = getGraphics();
        PoseStack poseStack = graphics.pose();

        poseStack.pushPose();

        poseStack.translate(
                widget.getPosition().xPos(),
                widget.getPosition().yPos(),
                0.0F
        );

        RenderUtil.setColour(widget.getColor());

        if (widget.isCroppedWidet()) {
            final IWidget cropRelative =
                    widget.getCropWidget() != null
                            ? widget.getCropWidget()
                            : widget;

            final IPoint pos = cropRelative.getAbsolutePosition();
            final IArea cropZone = widget.getCroppedZone();

            final IArea scissorArea = new Area(
                    pos.add(cropZone.pos()),
                    cropZone.size()
            );

            this.limitArea(scissorArea, guiWidth, guiHeight);
        }

        RenderSystem.disableDepthTest();
    }

    public final void postRender(final IWidget widget) {
        if (widget.isCroppedWidet()) {
            getGraphics().disableScissor();
        }

        RenderSystem.enableDepthTest();
        getGraphics().pose().popPose();

        RenderSystem.setShaderColor(
                1.0F,
                1.0F,
                1.0F,
                1.0F
        );
    }

    public ITexture getTexture(final Object key) {
        if (key instanceof ITexture texture) {
            return texture;
        }

        if (this.styleSheet == null || !this.styleSheet.hasTexture(key)) {
            return StyleSheetManager.getDefaultTexture(key);
        }

        return this.styleSheet.getTexture(key);
    }

    public void setTexture(@Nullable final ITexture texture) {
        if (texture != null) {
            RenderSystem.setShaderTexture(
                    0,
                    texture.getResourceLocation()
            );
        }
    }

    public void texture(final Object texture, final IPoint position) {
        this.texture(this.getTexture(texture), position);
    }

    public void texture(
            @Nullable final ITexture texture,
            final IPoint position
    ) {
        if (texture == null) {
            return;
        }

        this.setTexture(texture);

        final IPoint point = position.sub(
                texture.getBorder().getLeft(),
                texture.getBorder().getTop()
        );

        final IArea textureArea =
                texture.getArea().outset(texture.getBorder());

        blit(
                texture.getResourceLocation(),
                point.xPos(),
                point.yPos(),
                textureArea.pos().xPos(),
                textureArea.pos().yPos(),
                textureArea.size().xPos(),
                textureArea.size().yPos()
        );
    }

    public void texture(final Object window, final IArea area) {
        this.texture(this.getTexture(window), area);
    }

    public void texture(
            @Nullable final ITexture texture,
            final IArea area
    ) {
        if (texture == null) {
            return;
        }

        this.setTexture(texture);

        final IArea textureArea =
                texture.getArea().outset(texture.getBorder());

        final IArea targetArea =
                area.outset(texture.getBorder());

        if (
                textureArea.width() == targetArea.width()
                        && textureArea.height() == targetArea.height()
        ) {
            final IPoint position = targetArea.pos();

            blit(
                    texture.getResourceLocation(),
                    position.xPos(),
                    position.yPos(),
                    textureArea.pos().xPos(),
                    textureArea.pos().yPos(),
                    textureArea.size().xPos(),
                    textureArea.size().yPos()
            );
        } else {
            renderTexturePadded(
                    texture.getResourceLocation(),
                    targetArea,
                    textureArea,
                    texture.getTotalPadding()
            );
        }
    }

    public void limitArea(
            final IArea area,
            int guiWidth,
            int guiHeight
    ) {
        int x = area.pos().xPos();
        int y = area.pos().yPos();

        int width = area.size().xPos();
        int height = area.size().yPos();

        if (width <= 0 || height <= 0) {
            return;
        }

        getGraphics().enableScissor(
                x,
                y,
                x + width,
                y + height
        );
    }

    public int textHeight(final String text, final int width) {
        Font font = Minecraft.getInstance().font;

        return font.split(
                Component.literal(text),
                width
        ).size() * RenderUtil.getTextHeight();
    }

    public void texturePercentage(
            final ITexture texture,
            final IArea area,
            final Alignment direction,
            final float percentage
    ) {
        final float clampedPercentage =
                Math.max(0.0F, Math.min(1.0F, percentage));

        final int dist;

        final int dim;

        if (
                direction == Alignment.TOP
                        || direction == Alignment.BOTTOM
        ) {
            dist = Math.round(clampedPercentage * texture.height());
            dim = texture.height();
        } else {
            dist = Math.round(clampedPercentage * texture.width());
            dim = texture.width();
        }

        int x = area.pos().xPos();
        int y = area.pos().yPos();

        int width = area.size().xPos();
        int height = area.size().yPos();

        switch (direction) {
            case TOP -> height *= clampedPercentage;

            case RIGHT -> {
                x += (1.0F - clampedPercentage) * width;
                width *= clampedPercentage;
            }

            case LEFT -> width *= clampedPercentage;

            case BOTTOM -> {
                y += height - (int) (clampedPercentage * height);
                height *= clampedPercentage;
            }
        }

        this.texture(
                texture.crop(direction, dim - dist),
                new Area(x, y, width, height)
        );
    }
}
