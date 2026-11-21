package dragonshoard.forestry.core.gui.events;

import dragonshoard.forestry.api.core.gui.IWidget;

public class EventTextEdit extends EventValueChanged<String> {
	public EventTextEdit(final IWidget origin, final String text) {
		super(origin, text);
	}
}
