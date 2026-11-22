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

import java.util.Objects;

public class ControlUser extends Control implements ITooltip {

    private final String username;

    public ControlUser(
            final IWidget parent,
            final int x,
            final int y,
            final String username
    ) {
        super(parent, x, y, 16, 16);
        this.addAttribute(Attribute.MOUSE_OVER);
        this.username = username;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(
            final int guiWidth,
            final int guiHeight
    ) {
        CraftGUI.RENDER.texture(
                CraftGUITexture.USER_BUTTON,
                this.getArea()
        );
    }

    @Override
    public void getTooltip(
            final Tooltip tooltip,
            final TooltipFlag tooltipFlag
    ) {
        tooltip.setType(Tooltip.Type.USER);
        tooltip.add("Owner");

        if (!Objects.equals(this.username, "")) {
            tooltip.add(this.username);
        }

        tooltip.setMaxWidth(200);
    }
}