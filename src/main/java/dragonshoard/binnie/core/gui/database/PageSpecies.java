package dragonshoard.binnie.core.gui.database;

import dragonshoard.binnie.core.api.gui.IWidget;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;

public abstract class PageSpecies extends PageAbstract<IAlleleSpecies> {
	public PageSpecies(final IWidget parent, final DatabaseTab tab) {
		super(parent, tab);
	}
}
