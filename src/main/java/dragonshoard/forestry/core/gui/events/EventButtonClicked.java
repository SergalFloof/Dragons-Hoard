package dragonshoard.forestry.core.gui.events;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.core.gui.events.Event;

public class EventButtonClicked extends Event {
	public EventButtonClicked(final IWidget origin) {
		super(origin);
	}
}
