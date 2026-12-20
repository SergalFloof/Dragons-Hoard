
package dragonshoard.arboretum.lepidopterology.genetics.gui.database;



import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.core.gui.controls.ControlIndividualDisplay;
import dragonshoard.arboretum.core.gui.controls.ControlTextCentered;
import dragonshoard.arboretum.core.gui.database.DatabaseTab;
import dragonshoard.arboretum.core.gui.database.EnumDiscoveryState;
import dragonshoard.arboretum.core.gui.database.PageSpecies;
import dragonshoard.arboretum.core.gui.minecraft.MinecraftGUI;
import dragonshoard.arboretum.core.gui.window.Panel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PageSpeciesImage extends PageSpecies {

    private final ControlIndividualDisplay display;

    public PageSpeciesImage(final IWidget parent, final DatabaseTab tab) {
        super(parent, tab);

        new Panel(this, 7, 25, 130, 120, MinecraftGUI.PanelType.GRAY);

        this.display = new ControlIndividualDisplay(this, 12, 25, 120);
        this.display.setHasTooltip(false);

        new ControlTextCentered(this, 8, this.getValue().toString());
    }

    @Override
    public void onValueChanged(final IAlleleSpecies species) {
        this.display.setSpecies(species, EnumDiscoveryState.SHOW);
    }
}
