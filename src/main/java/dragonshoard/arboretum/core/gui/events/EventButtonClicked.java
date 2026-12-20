package dragonshoard.arboretum.core.gui.events;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.core.gui.events.Event;

public class EventButtonClicked extends Event {
	public EventButtonClicked(final IWidget origin) {
		super(origin);
	}
}
