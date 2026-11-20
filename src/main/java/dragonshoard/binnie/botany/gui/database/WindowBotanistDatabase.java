package dragonshoard.binnie.botany.gui.database;

import dragonshoard.binnie.botany.Botany;
import dragonshoard.binnie.botany.api.genetics.EnumFlowerColor;
import dragonshoard.binnie.botany.modules.ModuleFlowers;
import dragonshoard.binnie.core.api.gui.IArea;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.binnie.core.gui.controls.listbox.ControlListBox;
import dragonshoard.binnie.core.gui.controls.page.ControlPage;
import dragonshoard.binnie.core.gui.database.DatabaseConstants;
import dragonshoard.binnie.core.gui.database.DatabaseTab;
import dragonshoard.binnie.core.gui.database.IDatabaseMode;
import dragonshoard.binnie.core.gui.database.ModeWidgets;
import dragonshoard.binnie.core.gui.database.PageBranchOverview;
import dragonshoard.binnie.core.gui.database.PageBranchSpecies;
import dragonshoard.binnie.core.gui.database.PageBreeder;
import dragonshoard.binnie.core.gui.database.PageSpeciesClassification;
import dragonshoard.binnie.core.gui.database.PageSpeciesMutations;
import dragonshoard.binnie.core.gui.database.PageSpeciesOverview;
import dragonshoard.binnie.core.gui.database.PageSpeciesResultant;
import dragonshoard.binnie.core.gui.database.WindowAbstractDatabase;
import dragonshoard.binnie.core.gui.minecraft.Window;
import dragonshoard.binnie.core.util.I18N;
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
                new DatabaseTab(Botany.instance, "species.overview")
        );

        new PageSpeciesFlowerGenome(
                getInfoPages(Mode.SPECIES),
                new DatabaseTab(Botany.instance, "genome.title")
        );

        new PageSpeciesClassification(
                getInfoPages(Mode.SPECIES),
                new DatabaseTab(Botany.instance, "species.classification")
        );

        new PageSpeciesResultant(
                getInfoPages(Mode.SPECIES),
                new DatabaseTab(Botany.instance, "species.resultant")
        );

        new PageSpeciesMutations(
                getInfoPages(Mode.SPECIES),
                new DatabaseTab(Botany.instance, "species.further")
        );

        new PageBranchOverview(
                getInfoPages(Mode.BRANCHES),
                new DatabaseTab(Botany.instance, "branches.overview")
        );

        new PageBranchSpecies(
                getInfoPages(Mode.BRANCHES),
                new DatabaseTab(Botany.instance, "branches.species")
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
                new DatabaseTab(Botany.instance, "color.resultant")
        );

        new PageColorMix(
                getInfoPages(FlowerMode.Color),
                new DatabaseTab(Botany.instance, "color.further")
        );

        new PageBreeder(
                getInfoPages(Mode.BREEDER),
                getUsername(),
                new DatabaseTab(Botany.instance, "breeder")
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
            return I18N.localise(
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