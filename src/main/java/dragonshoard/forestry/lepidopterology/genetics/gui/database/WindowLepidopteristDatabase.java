
package dragonshoard.forestry.lepidopterology.genetics.gui.database;

import dragonshoard.forestry.core.gui.database.DatabaseTab;
import dragonshoard.forestry.core.gui.database.PageBranchOverview;
import dragonshoard.forestry.core.gui.database.PageBranchSpecies;
import dragonshoard.forestry.core.gui.database.PageBreeder;
import dragonshoard.forestry.core.gui.database.PageSpeciesClassification;
import dragonshoard.forestry.core.gui.database.PageSpeciesMutations;
import dragonshoard.forestry.core.gui.database.PageSpeciesOverview;
import dragonshoard.forestry.core.gui.database.PageSpeciesResultant;
import dragonshoard.forestry.core.gui.database.WindowAbstractDatabase;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.genetics.Genetics;
import dragonshoard.forestry.core.config.Constants;

import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class WindowLepidopteristDatabase extends WindowAbstractDatabase {

    public WindowLepidopteristDatabase(
            Player player,
            Dist side,
            boolean master
    ) {
        super(
                player,
                side,
                master,
                Genetics.butterflyBreedingSystem,
                160
        );
    }

    public static Window create(
            Player player,
            Dist side,
            boolean master
    ) {
        return new WindowLepidopteristDatabase(player, side, master);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    protected void addTabs() {
        new PageSpeciesOverview(
                this.getInfoPages(Mode.SPECIES),
                new DatabaseTab(
                		Constants.ASSETS,
                        "butterfly.species.overview"
                )
        );

        new PageSpeciesClassification(
                this.getInfoPages(Mode.SPECIES),
                new DatabaseTab(
                		Constants.ASSETS,
                        "butterfly.species.classification"
                )
        );

        new PageSpeciesImage(
                this.getInfoPages(Mode.SPECIES),
                new DatabaseTab(
                		Constants.ASSETS,
                        "butterfly.species.specimen"
                )
        );

        new PageSpeciesResultant(
                this.getInfoPages(Mode.SPECIES),
                new DatabaseTab(
                		Constants.ASSETS,
                        "butterfly.species.resultant"
                )
        );

        new PageSpeciesMutations(
                this.getInfoPages(Mode.SPECIES),
                new DatabaseTab(
                		Constants.ASSETS,
                        "butterfly.species.further"
                )
        );

        new PageBranchOverview(
                this.getInfoPages(Mode.BRANCHES),
                new DatabaseTab(
                		Constants.ASSETS,
                        "butterfly.branches.overview"
                )
        );

        new PageBranchSpecies(
                this.getInfoPages(Mode.BRANCHES),
                new DatabaseTab(
                		Constants.ASSETS,
                        "butterfly.branches.species"
                )
        );

        new PageBreeder(
                this.getInfoPages(Mode.BREEDER),
                this.getUsername(),
                new DatabaseTab(
                		Constants.ASSETS,
                        "butterfly.breeder"
                )
        );
    }

    @Override
    protected String getModId() {
        return Constants.ASSETS;
    }

    @Override
    protected String getBackgroundTextureName() {
        return "moth_database";
    }
}
