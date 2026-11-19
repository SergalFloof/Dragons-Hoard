package dragonshoard.binnie.core.gui.minecraft.control;

import dragonshoard.binnie.core.ModId;
import dragonshoard.binnie.core.api.gui.IWidget;
import dragonshoard.binnie.core.gui.Attribute;
import dragonshoard.binnie.core.gui.CraftGUI;
import dragonshoard.binnie.core.gui.ITooltip;
import dragonshoard.binnie.core.gui.KeyBindings;
import dragonshoard.binnie.core.gui.Tooltip;
import dragonshoard.binnie.core.gui.controls.core.Control;
import dragonshoard.binnie.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.binnie.core.util.I18N;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ControlHelp extends Control implements ITooltip {
	public ControlHelp(final IWidget parent, final int x, final int y) {
		super(parent, x, y, 16, 16);
		this.addAttribute(Attribute.MOUSE_OVER);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onRenderBackground(int guiWidth, int guiHeight) {
		CraftGUI.RENDER.texture(CraftGUITexture.HELP_BUTTON, this.getArea());
	}

	@Override
	public void getTooltip(final Tooltip tooltip, ITooltipFlag tooltipFlag) {
		this.getTooltip(tooltip);
	}

	@Override
	public void getHelpTooltip(final Tooltip tooltip, ITooltipFlag tooltipFlag) {
		this.getTooltip(tooltip);
	}

	private void getTooltip(final Tooltip tooltip) {
		tooltip.setMaxWidth(140);
		tooltip.setType(Tooltip.Type.HELP);
		tooltip.add(I18N.localise(ModId.CORE, "gui.help.title"));
		tooltip.add(I18N.localise(ModId.CORE, "gui.help.desc", KeyBindings.holdForHelpTooltips.getDisplayName()));
	}
}
