package dragonshoard.arboretum.core.gui.minecraft.control;

import com.mojang.blaze3d.vertex.PoseStack;

import dragonshoard.arboretum.api.core.gui.IPoint;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class ControlItemDisplay extends Control implements ITooltip {

    private boolean hasTooltip;
    private ItemStack itemStack;
    private boolean rotating;

    public ControlItemDisplay(IWidget parent, int x, int y) {
        this(parent, x, y, 16);
    }

    public ControlItemDisplay(
            IWidget parent,
            int x,
            int y,
            ItemStack stack,
            boolean tooltip
    ) {
        this(parent, x, y, 16);
        this.setItemStack(stack);

        if (tooltip) {
            this.setTooltip();
        }
    }

    public ControlItemDisplay(IWidget parent, int x, int y, int size) {
        super(parent, x, y, size, size);
        this.itemStack = ItemStack.EMPTY;
        this.hasTooltip = false;
        this.rotating = false;
    }

    public void setTooltip() {
        this.hasTooltip = true;
        this.addAttribute(Attribute.MOUSE_OVER);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        if (this.itemStack.isEmpty()) {
            return;
        }

        IPoint relativeToWindow = this.getAbsolutePosition()
                .sub(this.getTopParent().getPosition());

        if (relativeToWindow.xPos() > Window.get(this).getSize().xPos() + 100
                || relativeToWindow.yPos() > Window.get(this).getSize().yPos() + 100) {
            return;
        }

        GuiGraphics graphics = RenderUtil.getGuiGraphics();
        if (graphics == null) {
            return;
        }

        int size = this.getSize().xPos();

        PoseStack poseStack = graphics.pose();
        poseStack.pushPose();

        if (size != 16) {
            float scale = size / 16.0F;
            poseStack.scale(scale, scale, 1.0F);
        }

        RenderUtil.drawItem(Point.ZERO, this.itemStack, this.rotating);

        poseStack.popPose();
    }

    public ItemStack getItemStack() {
        return this.itemStack;
    }

    @Nullable
    @Override
    public Object getIngredient() {
        return this.getItemStack();
    }

    @Override
    public boolean showBasicHelpTooltipsByDefault() {
        return this.getItemStack().isEmpty();
    }

    public void setItemStack(ItemStack itemStack) {
        this.itemStack = itemStack;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(Tooltip tooltip, net.minecraft.world.item.TooltipFlag tooltipFlag) {
        if (this.hasTooltip && !this.itemStack.isEmpty()) {
            List<net.minecraft.network.chat.Component> itemStackTooltip =
                    this.itemStack.getTooltipLines(
                            Minecraft.getInstance().player,
                            tooltipFlag
                    );

            for (net.minecraft.network.chat.Component line : itemStackTooltip) {
                tooltip.add(line.getString());
            }

            tooltip.setItemStack(this.itemStack);
        }

        super.getTooltip(tooltip, tooltipFlag);
    }

    public void setRotating() {
        this.rotating = true;
    }

    public void setHasTooltip(boolean hasTooltip) {
        this.hasTooltip = hasTooltip;
    }
}