package dragonshoard.forestry.apiculture.genetics.gui.database;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.database.DatabaseTab;
import dragonshoard.forestry.core.gui.database.PageSpecies;
import dragonshoard.forestry.core.utils.Translator;

public class PageSpeciesClimate extends PageSpecies {
    private final ControlClimateBar tempBar;
    private final ControlClimateBar humidBar;

    public PageSpeciesClimate(IWidget parent, DatabaseTab tab) {
        super(parent, tab);
        new ControlTextCentered(this, 8, Translator.translateToLocal("for.gui.climate"));
        tempBar = new ControlClimateBar(this, 8, 24, 128, 12);
        humidBar = new ControlClimateBar(this, 8, 42, 128, 12, true);
    }

    @Override
    public void onValueChanged(IAlleleSpecies species) {
        tempBar.setSpecies((IAlleleBeeSpecies) species);
        humidBar.setSpecies((IAlleleBeeSpecies) species);
    }
}