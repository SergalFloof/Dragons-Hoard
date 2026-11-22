package dragonshoard.forestry.core.gui.controls;


import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.IPoint;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.controls.core.IControlValue;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ControlText extends Control implements IControlValue<String> {
	private String text;
	private final TextJustification align;

	public ControlText(final IWidget parent, final IPoint pos, final String text) {
		this(parent, new Area(pos, new Point(500, 0)), text, TextJustification.TOP_LEFT);
	}

	public ControlText(final IWidget parent, final IArea area, final String text, final TextJustification align) {
		super(parent, area.pos().xPos(), area.pos().yPos(), area.size().xPos(), area.size().yPos());
		this.text = text;
		this.align = align;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onRenderBackground(int guiWidth, int guiHeight) {
		RenderUtil.drawText(this.getArea(), this.align, this.text, this.getColor());
	}

	@Override
	public String getValue() {
		return this.text;
	}

	@Override
	public void setValue(final String text) {
		this.text = text;
	}
}
