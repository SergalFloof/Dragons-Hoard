package dragonshoard.binnie.botany.gui.database;

import dragonshoard.binnie.botany.api.genetics.IFlowerColor;
import dragonshoard.binnie.core.api.gui.IWidget;
import dragonshoard.binnie.core.gui.Attribute;
import dragonshoard.binnie.core.gui.ITooltip;
import dragonshoard.binnie.core.gui.Tooltip;
import dragonshoard.binnie.core.gui.controls.core.Control;
import dragonshoard.binnie.core.gui.controls.core.IControlValue;
import dragonshoard.binnie.core.gui.renderer.RenderUtil;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ControlColorDisplay extends Control implements IControlValue<IFlowerColor>, ITooltip {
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
	@SideOnly(Side.CLIENT)
	public void onRenderBackground(int guiWidth, int guiHeight) {
		RenderUtil.drawSolidRect(getArea(), -1);
		RenderUtil.drawSolidRect(getArea().inset(1), 0xff000000 + getValue().getColor(false));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void getTooltip(Tooltip tooltip, ITooltipFlag tooltipFlag) {
		super.getTooltip(tooltip, tooltipFlag);
		tooltip.add(value.getColorName());
	}
}
