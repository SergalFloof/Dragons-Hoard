package dragonshoard.arboretum.botany.gui.database;

import dragonshoard.arboretum.api.botany.genetics.IColorMix;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.controls.listbox.ControlListBox;

public class ControlColorMixBox extends ControlListBox<IColorMix> {
	private int index;
	private final Type type;

	public ControlColorMixBox(IWidget parent, int x, int y, int width, int height, Type type) {
		super(parent, x, y, width, height, 12);
		this.type = type;
	}

	@Override
	public IWidget createOption(IColorMix value, int y) {
		return new ControlColorMixItem(getContent(), value, y);
	}

	enum Type {
		RESULTANT,
		FURTHER,
	}
}
