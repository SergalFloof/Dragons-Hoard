
package dragonshoard.arboretum.arboriculture.gui.database;

import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.ITreeBreedingSystem;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.gui.controls.listbox.ControlListBox;
import dragonshoard.arboretum.core.gui.controls.page.ControlPage;
import dragonshoard.arboretum.core.gui.database.ControlItemStackOption;
import dragonshoard.arboretum.core.gui.database.DatabaseTab;
import dragonshoard.arboretum.core.gui.database.IDatabaseMode;
import dragonshoard.arboretum.core.gui.database.ModeWidgets;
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
import dragonshoard.arboretum.design.carpentry.CarpentryWoodMaterial;
import dragonshoard.core.util.Translator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

public class WindowArboristDatabase extends WindowAbstractDatabase {

    public static Window create(Player player, Dist side, boolean master) {
        return new WindowArboristDatabase(player, side, master);
    }

    public WindowArboristDatabase(
	        Player player,
	        Dist side,
	        boolean master
	) {
        super(
                player,
                side,
                master,
                ForestryManagerBase.getManager(ManagerGenetics.class).getSystem(TreeManager.treeRoot),
                120
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    protected void addTabs() {
        new PageSpeciesOverview(
                this.getInfoPages(Mode.SPECIES),
                new DatabaseTab(Constants.ARBORETUM_LANG_PREFIX, "species.overview")
        );

        new PageSpeciesTreeGenome(
                this.getInfoPages(Mode.SPECIES),
                new DatabaseTab(Constants.ARBORETUM_LANG_PREFIX, "species.genome")
        );

        new PageSpeciesClassification(
                this.getInfoPages(Mode.SPECIES),
                new DatabaseTab(Constants.ARBORETUM_LANG_PREFIX, "species.classification")
        );

        new PageSpeciesResultant(
                this.getInfoPages(Mode.SPECIES),
                new DatabaseTab(Constants.ARBORETUM_LANG_PREFIX, "species.resultant")
        );

        new PageSpeciesMutations(
                this.getInfoPages(Mode.SPECIES),
                new DatabaseTab(Constants.ARBORETUM_LANG_PREFIX, "species.further")
        );

        new PageBranchOverview(
                this.getInfoPages(Mode.BRANCHES),
                new DatabaseTab(Constants.ARBORETUM_LANG_PREFIX, "branches.overview")
        );

        new PageBranchSpecies(
                this.getInfoPages(Mode.BRANCHES),
                new DatabaseTab(Constants.ARBORETUM_LANG_PREFIX, "branches.species")
        );

        new PageBreeder(
                this.getInfoPages(Mode.BREEDER),
                this.getUsername(),
                new DatabaseTab(Constants.ARBORETUM_LANG_PREFIX, "breeder")
        );

        this.createMode(
                TreeMode.FRUIT,
                new ModeWidgets(TreeMode.FRUIT, this, (area, modePage) -> {
                    ControlListBox<ItemStack> controlListBox =
                            new ModeControlListBox(modePage, area);

                    ITreeBreedingSystem breedingSystem =
                            this.getBreedingSystem();

                    controlListBox.setOptions(
                            breedingSystem.getAllFruits()
                    );

                    return controlListBox;
                })
        );

        this.createMode(
                TreeMode.WOOD,
                new ModeWidgets(TreeMode.WOOD, this, (area, modePage) -> {
                    ControlListBox<ItemStack> controlListBox =
                            new ModeControlListBox(modePage, area);

                    ITreeBreedingSystem breedingSystem =
                            this.getBreedingSystem();

                    controlListBox.setOptions(
                            breedingSystem.getAllWoods()
                    );

                    return controlListBox;
                })
        );

        this.createMode(
                TreeMode.PLANKS,
                new ModeWidgets(TreeMode.PLANKS, this, (area, modePage) -> {
                    ControlListBox<ItemStack> controlListBox =
                            new ModeControlListBox(modePage, area);

                    List<ItemStack> planks = java.util.Arrays.stream(
                            CarpentryWoodMaterial.values()
                    )
                            .map(CarpentryWoodMaterial::getStack)
                            .filter(stack -> !stack.isEmpty())
                            .toList();

                    controlListBox.setOptions(planks);
                    return controlListBox;
                })
        );

        new PageFruit(
                this.getInfoPages(TreeMode.FRUIT),
                new DatabaseTab(Constants.ARBORETUM_LANG_PREFIX, "fruit.natural"),
                true
        );

        new PageFruit(
                this.getInfoPages(TreeMode.FRUIT),
                new DatabaseTab(Constants.ARBORETUM_LANG_PREFIX, "fruit.potential"),
                false
        );

        new PageWood(
                this.getInfoPages(TreeMode.WOOD),
                new DatabaseTab(Constants.ARBORETUM_LANG_PREFIX, "wood.natural")
        );

        new PagePlanksOverview(
                this.getInfoPages(TreeMode.PLANKS),
                new DatabaseTab(Constants.ARBORETUM_LANG_PREFIX, "planks.overview")
        );

        new PagePlanksTrees(
                this.getInfoPages(TreeMode.PLANKS),
                new DatabaseTab(Constants.ARBORETUM_LANG_PREFIX, "planks.natural")
        );
    }

    @Override
    protected String getModId() {
        return Constants.ASSETS;
    }

    @Override
    protected String getBackgroundTextureName() {
        return "TreeDatabase";
    }

    @Override
    public ITreeBreedingSystem getBreedingSystem() {
        return (ITreeBreedingSystem) super.getBreedingSystem();
    }

    enum TreeMode implements IDatabaseMode {
        FRUIT,
        WOOD,
        PLANKS;

        @Override
        public String getName() {
            return Translator.translateToLocal(
                    Constants.ARBORETUM_LANG_PREFIX + ".gui.database.mode."
                            + this.name().toLowerCase()
            );
        }
    }

    private static class ModeControlListBox
            extends ControlListBox<ItemStack> {

        public ModeControlListBox(
                ControlPage<IDatabaseMode> modePage,
                IArea area
        ) {
            super(
                    modePage,
                    area.xPos(),
                    area.yPos(),
                    area.width(),
                    area.height(),
                    12
            );
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public IWidget createOption(ItemStack value, int y) {
            return new ControlItemStackOption(
                    this.getContent(),
                    value,
                    y
            );
        }
    }
}
