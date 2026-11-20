package dragonshoard.binnie.core.gui.database;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.binnie.core.gui.controls.ControlText;
import dragonshoard.binnie.core.gui.controls.ControlTextCentered;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;

public class PageSpeciesResultant extends PageSpecies {
	private final ControlText title;
	private final ControlMutationBox list;

	public PageSpeciesResultant(final IWidget parent, final DatabaseTab tab) {
		super(parent, tab);
		this.title = new ControlTextCentered(this, 8, I18N.localise(DatabaseConstants.MUTATIONS_KEY + ".resultant"));
		this.list = new ControlMutationBox(this, 4, 20, 136, 152, ControlMutationBox.Type.Resultant);
	}

	@Override
	public void onValueChanged(final IAlleleSpecies species) {
		this.list.setSpecies(species);
	}
}
