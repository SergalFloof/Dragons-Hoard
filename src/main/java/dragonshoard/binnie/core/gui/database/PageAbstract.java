package dragonshoard.binnie.core.gui.database;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.controls.page.ControlPage;
import dragonshoard.forestry.core.gui.database.DatabaseTab;

public abstract class PageAbstract<T> extends ControlPage<DatabaseTab> {
	public PageAbstract(final IWidget parent, final DatabaseTab tab) {
		super(parent, 0, 0, parent.getSize().xPos(), parent.getSize().yPos(), tab);
	}

	public abstract void onValueChanged(final T p0);
}
