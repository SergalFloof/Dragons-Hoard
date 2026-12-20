package dragonshoard.arboretum.core.gui.database;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IClassification;
import dragonshoard.arboretum.core.gui.controls.listbox.ControlListBox;

class ControlBranchBox extends ControlListBox<IClassification> {
	public ControlBranchBox(final IWidget parent, final int x, final int y, final int width, final int height) {
		super(parent, x, y, width, height, 12);
	}

	@Override
	public IWidget createOption(final IClassification value, final int y) {
		return new ControlBranchBoxOption(this.getContent(), value, y);
	}
}
