package dragonshoard.arboretum.core.gui.minecraft.control;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import dragonshoard.arboretum.api.core.gui.Alignment;
import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.IPoint;
import dragonshoard.arboretum.api.core.gui.ITexture;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.geometry.Border;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.core.client.gui.TextJustification;
import net.minecraft.client.gui.GuiGraphics;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlSlide extends Control {

    private final IArea expanded;
    private final IArea shrunk;

    private boolean slideActive;

    private final Alignment anchor;

    private String label;

    public ControlSlide(
            final IWidget parent,
            final int x,
            final int y,
            final int w,
            final int h,
            final Alignment anchor2
    ) {
        super(parent, x, y, w, h);

        this.slideActive = true;
        this.label = null;

        this.addAttribute(Attribute.MOUSE_OVER);
        this.addAttribute(Attribute.BLOCK_TOOLTIP);

        this.expanded = new Area(this.getPosition(), this.getSize());
        this.anchor = anchor2.opposite();

        final int border = this.anchor.x() != 0
                ? this.expanded.width() - 6
                : this.expanded.height() - 6;

        this.shrunk = this.expanded.inset(
                new Border(this.anchor, border)
        );

        this.slideActive = false;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        super.onRenderBackground(guiWidth, guiHeight);

        if (this.label != null) {
            final int labelWidth = RenderUtil.getTextWidth(this.label) + 16;
            final int labelHeight = RenderUtil.getTextHeight() + 16;

            final boolean horizontal = this.anchor.x() != 0;

            final IArea area = this.isSlideActive()
                    ? this.expanded
                    : this.shrunk;

            IArea tabArea = new Area(
                    horizontal ? -labelHeight / 2 : -labelWidth / 2,
                    horizontal ? -labelWidth / 2 : -labelHeight / 2,
                    horizontal ? labelHeight : labelWidth,
                    horizontal ? labelWidth : labelHeight
            );

            final Point shift = new Point(
                    area.width() * (1 - this.anchor.x()) / 2,
                    area.height() * (1 - this.anchor.y()) / 2
            );

            tabArea = tabArea.shift(
                    shift.xPos() - (-3 + labelHeight / 2) * this.anchor.x(),
                    shift.yPos() - (-3 + labelHeight / 2) * this.anchor.y()
            );

            ITexture texture = CraftGUI.RENDER.getTexture(
                    this.isSlideActive()
                            ? CraftGUITexture.TAB
                            : CraftGUITexture.TAB_DISABLED
            ).crop(this.anchor.opposite(), 8);

            CraftGUI.RENDER.texture(texture, tabArea);

            texture = CraftGUI.RENDER.getTexture(
                    CraftGUITexture.TAB_OUTLINE
            ).crop(this.anchor.opposite(), 8);

            CraftGUI.RENDER.texture(texture, tabArea.inset(2));

            final Area labelArea = new Area(
                    -labelWidth / 2,
                    0,
                    labelWidth,
                    labelHeight
            );

            GuiGraphics graphics = RenderUtil.getGuiGraphics();

            if (graphics != null) {
                PoseStack poseStack = graphics.pose();

                poseStack.pushPose();

                poseStack.translate(
                        shift.xPos() + this.anchor.x() * 2,
                        shift.yPos() + this.anchor.y() * 2,
                        0
                );

                if (this.anchor.x() != 0) {
                    poseStack.mulPose(
                            Axis.ZP.rotationDegrees(90.0F * this.anchor.x())
                    );
                }

                if (this.anchor.y() > 0) {
                    poseStack.translate(0.0D, -labelHeight, 0.0D);
                }

                RenderUtil.drawText(
                        labelArea,
                        TextJustification.MIDDLE_CENTER,
                        this.label,
                        0xFFFFFF
                );

                poseStack.popPose();
            }
        }

        CraftGUI.RENDER.texture(
                CraftGUITexture.WINDOW,
                this.getArea()
        );

        final Object slideTexture =
                this.anchor == Alignment.BOTTOM
                        ? CraftGUITexture.SLIDE_DOWN
                        : this.anchor == Alignment.TOP
                                ? CraftGUITexture.SLIDE_UP
                                : this.anchor == Alignment.LEFT
                                        ? CraftGUITexture.SLIDE_LEFT
                                        : CraftGUITexture.SLIDE_RIGHT;

        CraftGUI.RENDER.texture(
                slideTexture,
                new Point(
                        (this.anchor.x() + 1) * this.getWidth() / 2 - 8,
                        (this.anchor.y() + 1) * this.getHeight() / 2 - 8
                )
        );
    }

    public boolean isSlideActive() {
        return this.slideActive;
    }

    @Override
    public void onUpdateClient() {
        final boolean mouseOver = this.isMouseOverWidget(
                this.getRelativeMousePosition()
        );

        if (mouseOver != this.slideActive) {
            this.setSlide(mouseOver);
        }
    }

    @Override
    public boolean isMouseOverWidget(final IPoint relativeMouse) {
        return this.getArea()
                .outset(this.isSlideActive() ? 16 : 8)
                .outset(new Border(this.anchor.opposite(), 16))
                .contains(relativeMouse);
    }

    @Override
    public boolean isChildVisible(final IWidget child) {
        return this.slideActive;
    }

    public void setSlide(final boolean active) {
        this.slideActive = active;

        final IArea area = this.isSlideActive()
                ? this.expanded
                : this.shrunk;

        this.setSize(area.size());
        this.setPosition(area.pos());
    }

    public void setLabel(final String label) {
        this.label = label;
    }
}