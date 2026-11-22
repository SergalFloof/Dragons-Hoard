package dragonshoard.forestry.botany.gui.database;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import dragonshoard.forestry.core.gui.Attribute;
import dragonshoard.forestry.core.gui.ITooltip;
import dragonshoard.forestry.core.gui.Tooltip;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.controls.core.IControlValue;
import dragonshoard.forestry.api.botany.genetics.IFlowerColor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlColorDisplay extends Control
        implements IControlValue<IFlowerColor>, ITooltip {

    private IFlowerColor value;

    public ControlColorDisplay(IWidget parent, int x, int y, IFlowerColor value) {
        super(parent, x, y, 16, 16);
        this.value = value;
        addAttribute(Attribute.MOUSE_OVER);
    }

    @Override
    public IFlowerColor getValue() {
        return value;
    }

    @Override
    public void setValue(IFlowerColor value) {
        this.value = value;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        RenderUtil.drawSolidRect(getArea(), -1);
        RenderUtil.drawSolidRect(
                getArea().inset(1),
                0xff000000 | (getValue().getColor(false) & 0x00ffffff)
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(Tooltip tooltip, TooltipFlag tooltipFlag) {
        super.getTooltip(tooltip, tooltipFlag);
        tooltip.add(value.getColorName());
    }
}