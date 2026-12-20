package dragonshoard.arboretum.core.gui.database;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.controls.page.ControlPage;

public abstract class PageAbstract<T> extends ControlPage<DatabaseTab> {
    public PageAbstract(final IWidget parent, final DatabaseTab tab) {
        super(parent, 0, 0, parent.getSize().xPos(), parent.getSize().yPos(), tab);
    }

    public abstract void onValueChanged(final T value);
}