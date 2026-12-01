package dragonshoard.forestry.apiculture.genetics.gui.database;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.database.DatabaseConstants;
import dragonshoard.forestry.core.gui.database.DatabaseTab;
import dragonshoard.forestry.core.gui.database.PageSpecies;
import dragonshoard.forestry.core.utils.Translator;

public class PageSpeciesProducts extends PageSpecies {
	private final ControlText title;
	private final ControlProductsBox productsBox;
	private final ControlText title2;
	private final ControlProductsBox specialitiesBox;

	public PageSpeciesProducts(IWidget parent, DatabaseTab tab) {
		super(parent, tab);
		title = new ControlTextCentered(this, 8, Translator.translateToLocal(DatabaseConstants.BEE_PRODUCTS_KEY + ".products"));
		productsBox = new ControlProductsBox(this, 4, 20, 136, 48, ControlProductsBox.Type.PRODUCTS);
		title2 = new ControlTextCentered(this, 68, Translator.translateToLocal(DatabaseConstants.BEE_PRODUCTS_KEY + ".specialties"));
		specialitiesBox = new ControlProductsBox(this, 4, 80, 136, 48, ControlProductsBox.Type.SPECIALTIES);
	}

	@Override
	public void onValueChanged(IAlleleSpecies species) {
		productsBox.setSpecies((IAlleleBeeSpecies) species);
		specialitiesBox.setSpecies((IAlleleBeeSpecies) species);
	}
}
