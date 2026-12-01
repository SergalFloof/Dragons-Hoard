
package dragonshoard.forestry.apiculture.genetics.gui.database;

import dragonshoard.forestry.core.config.Constants;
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
import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.modules.ForestryManagerBase;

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
        return "Database";
    }

    enum SpeciesTab {
        Overview(0x00ff),
        Genome(0xffff00),
        Productivity(0x00ffff),
        Climate(0xff0000),
        ResultantMutations(0xff00ff),
        FurtherMutations(0xff00);

        private final int color;

        SpeciesTab(int color) {
            this.color = color;
        }

        public int getColor() {
            return color;
        }
    }

    enum BranchesTab {
        Overview(0x0000ff),
        Species(0xff0000);

        private final int color;

        BranchesTab(int color) {
            this.color = color;
        }

        public int getColor() {
            return color;
        }
    }
}
