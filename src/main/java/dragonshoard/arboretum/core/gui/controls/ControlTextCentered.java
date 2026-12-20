package dragonshoard.arboretum.core.gui.controls;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.core.client.gui.TextJustification;

public class ControlTextCentered extends ControlText {
	public ControlTextCentered(final IWidget parent, final int y, final String text) {
		super(parent, new Area(new Point(0, y), new Point(parent.getSize().xPos(), 0)), text, TextJustification.TOP_CENTER);
	}
}
