package dragonshoard.binnie.core.gui.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.binnie.core.api.gui.Alignment;
import dragonshoard.binnie.core.api.gui.IArea;
import dragonshoard.binnie.core.api.gui.IBorder;
import dragonshoard.binnie.core.api.gui.IPoint;
import dragonshoard.binnie.core.api.gui.ITexture;
import dragonshoard.binnie.core.api.gui.IWidget;
import dragonshoard.binnie.core.gui.geometry.Area;
import dragonshoard.binnie.core.gui.resource.stylesheet.IStyleSheet;
import dragonshoard.binnie.core.gui.resource.stylesheet.StyleSheetManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

@OnlyIn(Dist.CLIENT)
public class TextureRenderer {

    private IStyleSheet styleSheet;

    private static void renderTexturePadded(
            net.minecraft.resources.ResourceLocation textureLocation,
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

        final int textureWidth = texture.width();
        final int textureHeight = texture.height();
        final int u = texture.xPos();
        final int v = texture.yPos();

        if (borderTop + borderBottom > height) {
            borderTop = height / 2;
            borderBottom = height / 2;
        }

        if (borderLeft + borderRight > width) {
            borderLeft = width / 2;
            borderRight = width / 2;
        }

        GuiGraphics graphics = getGraphics();

        // Four corners
        graphics.blit(posX, posY, u, v, borderLeft, borderTop);

        graphics.blit(
                posX + width - borderRight,
                posY,
                u + textureWidth - borderRight,
                v,
                borderRight,
                borderTop
        );

        graphics.blit(
                posX,
                posY + height - borderBottom,
                u,
                v + textureHeight - borderBottom,
                borderLeft,
                borderBottom
        );

        graphics.blit(
                posX + width - borderRight,
                posY + height - borderBottom,
                u + textureWidth - borderRight,
                v + textureHeight - borderBottom,
                borderRight,
                borderBottom
        );

        // Top, bottom, and center sections
        int texturingWidth;

        for (int currentXPos = borderLeft;
             currentXPos < width - borderRight;
             currentXPos += texturingWidth) {

            final int distanceXRemaining =
                    width - borderRight - currentXPos;

            texturingWidth = textureWidth - borderLeft - borderRight;

            if (texturingWidth > distanceXRemaining) {
                texturingWidth = distanceXRemaining;
            }

            if (texturingWidth <= 0) {
                break;
            }

            graphics.blit(
                    posX + currentXPos,
                    posY,
                    u + borderLeft,
                    v,
                    texturingWidth,
                    borderTop
            );

            graphics.blit(
                    posX + currentXPos,
                    posY + height - borderBottom,
                    u + borderLeft,
                    v + textureHeight - borderBottom,
                    texturingWidth,
                    borderBottom
            );

            int texturingHeight;

            for (int currentYPos = borderTop;
                 currentYPos < height - borderBottom;
                 currentYPos += texturingHeight) {

                final int distanceYRemaining =
                        height - borderBottom - currentYPos;

                texturingHeight =
                        textureHeight - borderTop - borderBottom;

                if (texturingHeight > distanceYRemaining) {
                    texturingHeight = distanceYRemaining;
                }

                if (texturingHeight <= 0) {
                    break;
                }

                graphics.blit(
                        posX + currentXPos,
                        posY + currentYPos,
                        u + borderLeft,
                        v + borderTop,
                        texturingWidth,
                        texturingHeight
                );
            }
        }

        // Left and right sections
        int texturingHeight;

        for (int currentYPos = borderTop;
             currentYPos < height - borderBottom;
             currentYPos += texturingHeight) {

            final int distanceYRemaining =
                    height - borderBottom - currentYPos;

            texturingHeight =
                    textureHeight - borderTop - borderBottom;

            if (texturingHeight > distanceYRemaining) {
                texturingHeight = distanceYRemaining;
            }

            if (texturingHeight <= 0) {
                break;
            }

            graphics.blit(
                    posX,
                    posY + currentYPos,
                    u,
                    v + borderTop,
                    borderLeft,
                    texturingHeight
            );

            graphics.blit(
                    posX + width - borderRight,
                    posY + currentYPos,
                    u + textureWidth - borderRight,
                    v + borderTop,
                    borderRight,
                    texturingHeight
            );
        }
    }

    private static GuiGraphics getGraphics() {
        GuiGraphics graphics = RenderUtil.getGuiGraphics();

        if (graphics == null) {
            throw new IllegalStateException(
                    "TextureRenderer was called outside an active GUI render pass."
            );
        }

        return graphics;
    }

    public void setStyleSheet(final IStyleSheet styleSheet) {
        this.styleSheet = styleSheet;
    }

    public final void preRender(
            final IWidget widget,
            final int guiWidth,
            final int guiHeight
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

            this.limitArea(
                    new Area(
                            pos.add(cropZone.pos()),
                            cropZone.size()
                    ),
                    guiWidth,
                    guiHeight
            );
        }

        RenderSystem.disableDepthTest();
    }

    public final void postRender(final IWidget widget) {
        if (widget.isCroppedWidet()) {
            getGraphics().disableScissor();
        }

        RenderSystem.enableDepthTest();
        getGraphics().pose().popPose();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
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
            BinnieCore.getBinnieProxy().bindTexture(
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

        getGraphics().blit(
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

        if (textureArea.width() == targetArea.width()
                && textureArea.height() == targetArea.height()) {

            final IPoint position = targetArea.pos();

            getGraphics().blit(
                    position.xPos(),
                    position.yPos(),
                    textureArea.pos().xPos(),
                    textureArea.pos().yPos(),
                    textureArea.size().xPos(),
                    textureArea.size().yPos()
            );
        } else {
            renderTexturePadded(
                    targetArea,
                    textureArea,
                    texture.getTotalPadding()
            );
        }
    }

    public void limitArea(
            final IArea area,
            final int guiWidth,
            final int guiHeight
    ) {
        getGraphics().enableScissor(
                area.pos().xPos(),
                area.pos().yPos(),
                area.pos().xPos() + area.size().xPos(),
                area.pos().yPos() + area.size().yPos()
        );
    }

    public int textHeight(final String text, final int width) {
        return Minecraft.getInstance().font.split(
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

        final int dist =
                (direction == Alignment.TOP || direction == Alignment.BOTTOM)
                        ? Math.round(clampedPercentage * texture.height())
                        : Math.round(clampedPercentage * texture.width());

        final int dim =
                (direction == Alignment.TOP || direction == Alignment.BOTTOM)
                        ? texture.height()
                        : texture.width();

        int x = area.pos().xPos();
        int y = area.pos().yPos();
        int w = area.size().xPos();
        int h = area.size().yPos();

        switch (direction) {
            case TOP -> h = Math.round(h * clampedPercentage);

            case RIGHT -> {
                x += Math.round((1.0F - clampedPercentage) * w);
                w = Math.round(w * clampedPercentage);
            }

            case LEFT -> w = Math.round(w * clampedPercentage);

            case BOTTOM -> {
                y += h - Math.round(clampedPercentage * h);
                h = Math.round(h * clampedPercentage);
            }
        }

        this.texture(
                texture.crop(direction, dim - dist),
                new Area(x, y, w, h)
        );
    }
    
    private static void blit(
            net.minecraft.resources.ResourceLocation texture,
            int x,
            int y,
            int u,
            int v,
            int width,
            int height
    ) {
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
}