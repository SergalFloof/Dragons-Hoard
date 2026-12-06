
package dragonshoard.forestry.lepidopterology.genetics.gui.database;

import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.gui.database.PageSpeciesImage;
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
                ExtraTrees.mothBreedingSystem,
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
                        Constants.EXTRA_TREES_MOD_ID,
                        "butterfly.species.overview"
                )
        );

        new PageSpeciesClassification(
                this.getInfoPages(Mode.SPECIES),
                new DatabaseTab(
                        Constants.EXTRA_TREES_MOD_ID,
                        "butterfly.species.classification"
                )
        );

        new PageSpeciesImage(
                this.getInfoPages(Mode.SPECIES),
                new DatabaseTab(
                        Constants.EXTRA_TREES_MOD_ID,
                        "butterfly.species.specimen"
                )
        );

        new PageSpeciesResultant(
                this.getInfoPages(Mode.SPECIES),
                new DatabaseTab(
                        Constants.EXTRA_TREES_MOD_ID,
                        "butterfly.species.resultant"
                )
        );

        new PageSpeciesMutations(
                this.getInfoPages(Mode.SPECIES),
                new DatabaseTab(
                        Constants.EXTRA_TREES_MOD_ID,
                        "butterfly.species.further"
                )
        );

        new PageBranchOverview(
                this.getInfoPages(Mode.BRANCHES),
                new DatabaseTab(
                        Constants.EXTRA_TREES_MOD_ID,
                        "butterfly.branches.overview"
                )
        );

        new PageBranchSpecies(
                this.getInfoPages(Mode.BRANCHES),
                new DatabaseTab(
                        Constants.EXTRA_TREES_MOD_ID,
                        "butterfly.branches.species"
                )
        );

        new PageBreeder(
                this.getInfoPages(Mode.BREEDER),
                this.getUsername(),
                new DatabaseTab(
                        Constants.EXTRA_TREES_MOD_ID,
                        "butterfly.breeder"
                )
        );
    }

    @Override
    protected String getModId() {
        return ExtraTrees.instance.getModId();
    }

    @Override
    protected String getBackgroundTextureName() {
        return "MothDatabase";
    }
}
