package dragonshoard.arboretum.core.gui.database;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IClassification;
import dragonshoard.arboretum.core.gui.controls.ControlTextCentered;
import dragonshoard.arboretum.core.gui.events.EventValueChanged;
import dragonshoard.core.util.Translator;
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