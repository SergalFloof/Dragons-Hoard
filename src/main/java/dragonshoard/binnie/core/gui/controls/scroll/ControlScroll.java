package dragonshoard.binnie.core.gui.controls.scroll;

import dragonshoard.binnie.core.gui.controls.core.Control;
import dragonshoard.forestry.api.core.gui.IWidget;

public class ControlScroll extends Control {
	private final IControlScrollable scrollWidget;

	public ControlScroll(final IWidget parent, final int x, final int y, final int width, final int height, final IControlScrollable scrollWidget) {
		super(parent, x, y, width, height);
		this.scrollWidget = scrollWidget;
		new ControlScrollBar(this);
	}

	public IControlScrollable getScrollableWidget() {
		return this.scrollWidget;
	}
}
