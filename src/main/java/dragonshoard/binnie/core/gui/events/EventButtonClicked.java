package dragonshoard.binnie.core.gui.events;

import dragonshoard.binnie.core.api.gui.IWidget;
import dragonshoard.binnie.core.api.gui.events.Event;

public class EventButtonClicked extends Event {
	public EventButtonClicked(final IWidget origin) {
		super(origin);
	}
}
