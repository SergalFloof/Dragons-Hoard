package dragonshoard.forestry.botany.gui.database;


import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.botany.Botany;
import dragonshoard.forestry.botany.modules.ModuleFlowers;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.controls.listbox.ControlListBox;
import dragonshoard.forestry.core.gui.controls.page.ControlPage;
import dragonshoard.forestry.core.gui.database.DatabaseConstants;
import dragonshoard.forestry.core.gui.database.DatabaseTab;
import dragonshoard.forestry.core.gui.database.IDatabaseMode;
import dragonshoard.forestry.core.gui.database.ModeWidgets;
import dragonshoard.forestry.core.gui.database.PageBranchOverview;
import dragonshoard.forestry.core.gui.database.PageBranchSpecies;
import dragonshoard.forestry.core.gui.database.PageBreeder;
import dragonshoard.forestry.core.gui.database.PageSpeciesClassification;
import dragonshoard.forestry.core.gui.database.PageSpeciesMutations;
import dragonshoard.forestry.core.gui.database.PageSpeciesOverview;
import dragonshoard.forestry.core.gui.database.PageSpeciesResultant;
import dragonshoard.forestry.core.gui.database.WindowAbstractDatabase;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.api.botany.genetics.IAlleleFlowerColor;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Arrays;
import java.util.List;

public class WindowBotanistDatabase extends WindowAbstractDatabase {

    public WindowBotanistDatabase(Player player, Dist side, boolean nei) {
        super(player, side, nei, ModuleFlowers.flowerBreedingSystem, 130);
    }

    public static Window create(Player player, Dist side, boolean nei) {
        return new WindowBotanistDatabase(player, side, nei);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    protected void addTabs() {
        new PageSpeciesOverview(
                getInfoPages(Mode.SPECIES),
                new DatabaseTab(Constants.BOTANY_MOD_ID, "species.overview")
        );

        new PageSpeciesFlowerGenome(
                getInfoPages(Mode.SPECIES),
                new DatabaseTab(Constants.BOTANY_MOD_ID, "genome.title")
        );

        new PageSpeciesClassification(
                getInfoPages(Mode.SPECIES),
                new DatabaseTab(Constants.BOTANY_MOD_ID, "species.classification")
        );

        new PageSpeciesResultant(
                getInfoPages(Mode.SPECIES),
                new DatabaseTab(Constants.BOTANY_MOD_ID, "species.resultant")
        );

        new PageSpeciesMutations(
                getInfoPages(Mode.SPECIES),
                new DatabaseTab(Constants.BOTANY_MOD_ID, "species.further")
        );

        new PageBranchOverview(
                getInfoPages(Mode.BRANCHES),
                new DatabaseTab(Constants.BOTANY_MOD_ID, "branches.overview")
        );

        new PageBranchSpecies(
                getInfoPages(Mode.BRANCHES),
                new DatabaseTab(Constants.BOTANY_MOD_ID, "branches.species")
        );

        createMode(
                FlowerMode.Color,
                new ModeWidgets(
                        FlowerMode.Color,
                        this,
                        (area, modePage) -> {
                            FlowerColorControlListBox listBox =
                                    new FlowerColorControlListBox(modePage, area);

                            List<IAlleleFlowerColor> colors = Arrays.stream(EnumFlowerColor.values())
                                    .map(EnumFlowerColor::getFlowerColorAllele)
                                    .toList();

                            listBox.setOptions(colors);
                            return listBox;
                        }
                )
        );

        new PageColorMixResultant(
                getInfoPages(FlowerMode.Color),
                new DatabaseTab(Constants.BOTANY_MOD_ID, "color.resultant")
        );

        new PageColorMix(
                getInfoPages(FlowerMode.Color),
                new DatabaseTab(Constants.BOTANY_MOD_ID, "color.further")
        );

        new PageBreeder(
                getInfoPages(Mode.BREEDER),
                getUsername(),
                new DatabaseTab(Constants.BOTANY_MOD_ID, "breeder")
        );
    }

    @Override
    protected String getModId() {
        return Botany.instance.getModId();
    }

    @Override
    protected String getBackgroundTextureName() {
        return "FlowerDatabase";
    }

    enum FlowerMode implements IDatabaseMode {
        Color;

        @Override
        public String getName() {
            return Translator.translateToLocal(
                    DatabaseConstants.BOTANY_TAB_KEY + '.' + name().toLowerCase()
            );
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static class FlowerColorControlListBox
            extends ControlListBox<IAlleleFlowerColor> {

        public FlowerColorControlListBox(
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
        public IWidget createOption(IAlleleFlowerColor value, int y) {
            return new ControlColorOption(getContent(), value, y);
        }
    }
}