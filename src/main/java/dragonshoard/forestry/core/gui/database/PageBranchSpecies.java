package dragonshoard.forestry.core.gui.database;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.events.EventValueChanged;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IClassification;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PageBranchSpecies extends PageBranch {

    private final ControlTextCentered pageBranchSpeciesTitle;
    private final ControlSpeciesBox pageBranchSpeciesSpeciesList;

    public PageBranchSpecies(
            final IWidget parent,
            final DatabaseTab tab
    ) {
        super(parent, tab);

        this.pageBranchSpeciesTitle = new ControlTextCentered(
                this,
                8,
                Translator.translateToLocal(DatabaseConstants.SPECIES_KEY)
        );

        this.pageBranchSpeciesSpeciesList = new ControlSpeciesBox(
                this,
                4,
                20,
                136,
                152
        );

        this.addEventHandler(EventValueChanged.class, event -> {
            if (event.isOrigin(this.pageBranchSpeciesSpeciesList)) {
                ((WindowAbstractDatabase) this.getTopParent())
                        .gotoSpecies((IAlleleSpecies) event.getValue());
            }
        });
    }

    @Override
    public void onValueChanged(final IClassification branch) {
        this.pageBranchSpeciesSpeciesList.setBranch(branch);
    }
}