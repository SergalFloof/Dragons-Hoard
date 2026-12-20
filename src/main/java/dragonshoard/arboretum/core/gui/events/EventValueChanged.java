package dragonshoard.arboretum.core.gui.events;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.core.gui.events.Event;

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
