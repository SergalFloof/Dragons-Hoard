
package dragonshoard.arboretum.apiculture.genetics.gui.database;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.gui.database.DatabaseTab;
import dragonshoard.arboretum.core.gui.database.PageBranchOverview;
import dragonshoard.arboretum.core.gui.database.PageBranchSpecies;
import dragonshoard.arboretum.core.gui.database.PageBreeder;
import dragonshoard.arboretum.core.gui.database.PageSpeciesClassification;
import dragonshoard.arboretum.core.gui.database.PageSpeciesMutations;
import dragonshoard.arboretum.core.gui.database.PageSpeciesOverview;
import dragonshoard.arboretum.core.gui.database.PageSpeciesResultant;
import dragonshoard.arboretum.core.gui.database.WindowAbstractDatabase;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class WindowApiaristDatabase extends WindowAbstractDatabase {

    public WindowApiaristDatabase(
            Player player,
            Dist side,
            boolean master
    ) {
    	super(
    	        player,
    	        side,
    	        master,
    	        ForestryManagerBase
    	                .getManager(ManagerGenetics.class)
    	                .getSystem(BeeManager.beeRoot),
    	        110
    	);
    }

    public static Window create(
            Player player,
            Dist side,
            boolean master
    ) {
        return new WindowApiaristDatabase(player, side, master);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    protected void addTabs() {
        new PageSpeciesOverview(
                getInfoPages(Mode.SPECIES),
                new DatabaseTab(
                        Constants.GENETICS_MOD_ID,
                        "species.overview"
                )
        );

        new PageSpeciesClassification(
                getInfoPages(Mode.SPECIES),
                new DatabaseTab(
                        Constants.GENETICS_MOD_ID,
                        "species.classification"
                )
        );

        new PageSpeciesGenome(
                getInfoPages(Mode.SPECIES),
                new DatabaseTab(
                        Constants.GENETICS_MOD_ID,
                        "species.genome"
                )
        );

        new PageSpeciesProducts(
                getInfoPages(Mode.SPECIES),
                new DatabaseTab(
                        Constants.GENETICS_MOD_ID,
                        "species.products"
                )
        );

        new PageSpeciesClimate(
                getInfoPages(Mode.SPECIES),
                new DatabaseTab(
                        Constants.GENETICS_MOD_ID,
                        "species.climate"
                )
        );

        new PageSpeciesResultant(
                getInfoPages(Mode.SPECIES),
                new DatabaseTab(
                        Constants.GENETICS_MOD_ID,
                        "species.resultant"
                )
        );

        new PageSpeciesMutations(
                getInfoPages(Mode.SPECIES),
                new DatabaseTab(
                        Constants.GENETICS_MOD_ID,
                        "species.further"
                )
        );

        new PageBranchOverview(
                getInfoPages(Mode.BRANCHES),
                new DatabaseTab(
                        Constants.GENETICS_MOD_ID,
                        "branches.overview"
                )
        );

        new PageBranchSpecies(
                getInfoPages(Mode.BRANCHES),
                new DatabaseTab(
                        Constants.GENETICS_MOD_ID,
                        "branches.species"
                )
        );

        new PageBreeder(
                getInfoPages(Mode.BREEDER),
                getUsername(),
                new DatabaseTab(
                        Constants.GENETICS_MOD_ID,
                        "breeder"
                )
        );
    }

    @Override
    public String getModId() {
        return Constants.ASSETS;
    }

    @Override
    public String getBackgroundTextureName() {
        return "fromextrabees/database";
    }
}
