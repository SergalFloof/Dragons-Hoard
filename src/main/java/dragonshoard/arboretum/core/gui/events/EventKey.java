package dragonshoard.arboretum.core.gui.events;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.core.gui.events.Event;

public abstract class EventKey extends Event {
	private final char character;
	private final int key;

	public EventKey(final IWidget origin, final char character, final int key) {
		super(origin);
		this.character = character;
		this.key = key;
	}

	public char getCharacter() {
		return this.character;
	}

	public int getKey() {
		return this.key;
	}

	public static class Down extends EventKey {
		public Down(final IWidget origin, final char character, final int key) {
			super(origin, character, key);
		}
	}
}
