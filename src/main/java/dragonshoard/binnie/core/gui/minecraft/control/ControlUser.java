package dragonshoard.binnie.core.gui.minecraft.control;

import dragonshoard.binnie.core.api.gui.IWidget;
import dragonshoard.binnie.core.gui.Attribute;
import dragonshoard.binnie.core.gui.CraftGUI;
import dragonshoard.binnie.core.gui.ITooltip;
import dragonshoard.binnie.core.gui.Tooltip;
import dragonshoard.binnie.core.gui.controls.core.Control;
import dragonshoard.binnie.core.gui.resource.textures.CraftGUITexture;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Objects;

public class ControlUser extends Control implements ITooltip {
	private final String username;

	public ControlUser(final IWidget parent, final int x, final int y, final String username) {
		super(parent, x, y, 16, 16);
		this.addAttribute(Attribute.MOUSE_OVER);
		this.username = username;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onRenderBackground(int guiWidth, int guiHeight) {
		CraftGUI.RENDER.texture(CraftGUITexture.USER_BUTTON, this.getArea());
	}

	@Override
	public void getTooltip(final Tooltip tooltip, ITooltipFlag tooltipFlag) {
		tooltip.setType(Tooltip.Type.USER);
		tooltip.add("Owner");
		if (!Objects.equals(this.username, "")) {
			tooltip.add(this.username);
		}
		tooltip.setMaxWidth(200);
	}
}
