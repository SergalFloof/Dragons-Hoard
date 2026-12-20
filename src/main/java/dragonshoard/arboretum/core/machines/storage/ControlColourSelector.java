package dragonshoard.arboretum.core.machines.storage;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.controls.core.IControlValue;
import dragonshoard.arboretum.core.gui.minecraft.EnumColor;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

class ControlColourSelector extends Control implements ITooltip, IControlValue<EnumColor> {

    private EnumColor value;

    public ControlColourSelector(
            IWidget parent,
            int x,
            int y,
            int width,
            int height,
            EnumColor value
    ) {
        super(parent, x, y, width, height);
        this.setValue(value);
        this.addAttribute(Attribute.MOUSE_OVER);
    }

    @Override
    public void getTooltip(Tooltip tooltip, TooltipFlag tooltipFlag) {
        tooltip.add(this.value.toString());
    }

    @Override
    public EnumColor getValue() {
        return this.value;
    }

    @Override
    public void setValue(EnumColor value) {
        this.value = value;
        this.setColor(value.getColor());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        super.onRenderBackground(guiWidth, guiHeight);

        int color = -16777216 + this.value.getColor();
        RenderUtil.drawGradientRect(this.getArea(), color, color);
    }
}