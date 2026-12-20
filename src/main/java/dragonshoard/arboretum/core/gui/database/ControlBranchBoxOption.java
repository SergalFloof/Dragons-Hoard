package dragonshoard.arboretum.core.gui.database;

import dragonshoard.arboretum.api.genetics.IClassification;
import dragonshoard.arboretum.core.gui.controls.listbox.ControlList;
import dragonshoard.arboretum.core.gui.controls.listbox.ControlTextOption;

class ControlBranchBoxOption extends ControlTextOption<IClassification> {
	public ControlBranchBoxOption(final ControlList<IClassification> controlList, final IClassification option, final int y) {
		super(controlList, option, option.getName().contains(".") ? option.getScientific() : option.getName(), y);
	}
}
