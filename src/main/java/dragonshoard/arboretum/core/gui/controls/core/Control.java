package dragonshoard.arboretum.core.gui.controls.core;

import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.ITooltipHelp;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.Widget;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.Window;

public class Control extends Widget implements ITooltipHelp, ITooltip {

    private final List<String> helpStrings;
    private final List<String> tooltipStrings;

    public Control(IWidget parent, int xPos, int yPos, int width, int height) {
        super(parent);
        this.helpStrings = new ArrayList<>();
        this.tooltipStrings = new ArrayList<>();
        this.position = new Point(xPos, yPos);
        this.size = new Point(width, height);
    }

    public Control(IWidget parent, IArea area) {
        this(parent, area.xPos(), area.yPos(), area.width(), area.height());
    }

    public void addHelp(String string) {
        this.helpStrings.add(string);
    }

    public void addHelp(String[] strings) {
        for (String string : strings) {
            this.addHelp(string);
        }
    }

    public void addTooltip(String string) {
        this.addAttribute(Attribute.MOUSE_OVER);
        this.tooltipStrings.add(string);
    }

    public void addTooltip(String[] strings) {
        for (String string : strings) {
            this.addTooltip(string);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getHelpTooltip(Tooltip tooltip, TooltipFlag tooltipFlag) {
        tooltip.add(this.helpStrings);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(Tooltip tooltip, TooltipFlag tooltipFlag) {
        tooltip.add(this.tooltipStrings);
    }

    public Window getWindow() {
        return (Window) this.getTopParent();
    }
}