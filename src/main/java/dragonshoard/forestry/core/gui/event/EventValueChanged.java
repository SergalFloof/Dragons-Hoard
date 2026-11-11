package dragonshoard.forestry.core.gui.event;

import javax.annotation.Nullable;

import dragonshoard.forestry.api.gui.IGuiElement;
import dragonshoard.forestry.api.gui.events.GuiElementEvent;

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
