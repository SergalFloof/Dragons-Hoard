package dragonshoard.forestry.core.gui.minecraft.control;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.forestry.core.machines.power.PowerSystem;
import dragonshoard.forestry.core.gui.Attribute;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.ITooltip;
import dragonshoard.forestry.core.gui.Tooltip;
import dragonshoard.forestry.core.gui.controls.core.Control;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlPowerSystem extends Control implements ITooltip {

    private final PowerSystem system;

    public ControlPowerSystem(
            final IWidget parent,
            final int x,
            final int y,
            final PowerSystem system
    ) {
        super(parent, x, y, 16, 16);
        this.addAttribute(Attribute.MOUSE_OVER);
        this.system = system;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        CraftGUI.RENDER.texture(
                CraftGUITexture.POWER_BUTTON,
                this.getArea()
        );
    }

    @Override
    public void getTooltip(
            final Tooltip tooltip,
            TooltipFlag tooltipFlag
    ) {
        tooltip.setType(Tooltip.Type.POWER);
        tooltip.add("Power Supply");
        tooltip.add("Powered by " + this.system.getUnitName());
        tooltip.setMaxWidth(200);
    }
}