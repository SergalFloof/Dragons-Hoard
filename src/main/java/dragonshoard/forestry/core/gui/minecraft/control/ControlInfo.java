package dragonshoard.forestry.core.gui.minecraft.control;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.forestry.core.gui.Attribute;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.ITooltip;
import dragonshoard.forestry.core.gui.Tooltip;
import dragonshoard.forestry.core.gui.controls.core.Control;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlInfo extends Control implements ITooltip {

    private final String info;

    public ControlInfo(final IWidget parent, final int x, final int y, final String info) {
        super(parent, x, y, 16, 16);
        this.addAttribute(Attribute.MOUSE_OVER);
        this.info = info;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        CraftGUI.RENDER.texture(CraftGUITexture.INFO_BUTTON, this.getArea());
    }

    @Override
    public void getTooltip(final Tooltip tooltip, TooltipFlag tooltipFlag) {
        tooltip.setType(Tooltip.Type.INFORMATION);
        tooltip.add("Info");
        tooltip.add(this.info);
        tooltip.setMaxWidth(200);
    }
}