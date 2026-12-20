package dragonshoard.arboretum.api.core.gui.events;

import dragonshoard.arboretum.api.core.gui.IWidget;

public class Event {
	private final IWidget origin;

	public Event(final IWidget origin) {
		this.origin = origin;
	}

	public IWidget getOrigin() {
		return this.origin;
	}

	public boolean isOrigin(final IWidget widget) {
		return this.origin == widget;
	}
}
