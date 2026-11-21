package dragonshoard.forestry.core.gui.events;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.core.gui.events.Event;

import javax.annotation.Nullable;

public class EventValueChanged<T> extends Event {
	@Nullable
	private final T value;

	public EventValueChanged(final IWidget origin, @Nullable final T value) {
		super(origin);
		this.value = value;
	}

	@Nullable
	public T getValue() {
		return this.value;
	}
}
