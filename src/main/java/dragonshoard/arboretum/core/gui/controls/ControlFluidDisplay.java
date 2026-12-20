package dragonshoard.arboretum.core.gui.controls;


import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.gui.IPoint;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;

public class ControlFluidDisplay extends Control implements ITooltip {

    @Nullable
    private FluidStack fluidStack;

    private boolean hasTooltip;

    public ControlFluidDisplay(
            final IWidget parent,
            final int x,
            final int y
    ) {
        this(parent, x, y, 16);
    }

    public ControlFluidDisplay(
            final IWidget parent,
            final int x,
            final int y,
            final FluidStack stack,
            final boolean tooltip
    ) {
        this(parent, x, y, 16);
        this.setFluidStack(stack);

        if (tooltip) {
            this.setTooltip();
        }
    }

    public ControlFluidDisplay(
            final IWidget parent,
            final int x,
            final int y,
            final int size
    ) {
        super(parent, x, y, size, size);

        this.fluidStack = null;
        this.hasTooltip = false;
    }

    public void setTooltip() {
        this.hasTooltip = true;
        this.addAttribute(Attribute.MOUSE_OVER);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderForeground(
            final int guiWidth,
            final int guiHeight
    ) {
        if (this.fluidStack == null || this.fluidStack.isEmpty()) {
            return;
        }

        final IPoint relativeToWindow = this.getAbsolutePosition()
                .sub(this.getTopParent().getPosition());

        if (relativeToWindow.xPos() > Window.get(this).getSize().xPos() + 100
                || relativeToWindow.yPos() > Window.get(this).getSize().yPos() + 100) {
            return;
        }

        final GuiGraphics graphics = RenderUtil.getGuiGraphics();

        if (graphics == null) {
            return;
        }

        final float scale = this.getSize().xPos() / 16.0F;

        graphics.pose().pushPose();

        if (scale != 1.0F) {
            graphics.pose().scale(scale, scale, 1.0F);
        }

        RenderUtil.drawFluid(Point.ZERO, this.fluidStack);

        graphics.pose().popPose();
    }

    public void setFluidStack(@Nullable final FluidStack fluidStack) {
        this.fluidStack = fluidStack;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(
            final Tooltip tooltip,
            final TooltipFlag tooltipFlag
    ) {
        if (this.hasTooltip && this.fluidStack != null && !this.fluidStack.isEmpty()) {
            tooltip.add(this.fluidStack.getDisplayName().getString());
        }
    }
}