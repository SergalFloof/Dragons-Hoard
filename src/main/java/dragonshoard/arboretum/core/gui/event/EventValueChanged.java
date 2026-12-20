package dragonshoard.arboretum.core.gui.event;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.api.gui.events.GuiElementEvent;

public class EventValueChanged<V> extends GuiElementEvent {
	@Nullable
	private final V value;

	public EventValueChanged(IGuiElement origin, V value) {
		super(origin);
		this.value = value;
	}

	@Nullable
	public V getValue() {
		return value;
	}
}
