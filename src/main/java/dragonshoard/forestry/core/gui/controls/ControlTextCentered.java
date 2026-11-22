package dragonshoard.forestry.core.gui.controls;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.geometry.TextJustification;

public class ControlTextCentered extends ControlText {
	public ControlTextCentered(final IWidget parent, final int y, final String text) {
		super(parent, new Area(new Point(0, y), new Point(parent.getSize().xPos(), 0)), text, TextJustification.TOP_CENTER);
	}
}
