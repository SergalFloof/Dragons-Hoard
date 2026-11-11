
package dragonshoard.forestry.apiculture.genetics;

import java.util.function.Function;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeChromosome;
import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.DatabaseMode;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IDatabaseTab;
import dragonshoard.forestry.api.gui.GuiElementAlignment;
import dragonshoard.forestry.api.gui.IDatabaseElement;
import dragonshoard.forestry.api.gui.style.ITextStyle;
import dragonshoard.forestry.api.gui.style.TextStyleBuilder;
import dragonshoard.forestry.core.genetics.alleles.AlleleBoolean;
import dragonshoard.forestry.core.gui.elements.GuiElementFactory;
import dragonshoard.forestry.core.render.ColourProperties;
import dragonshoard.forestry.core.utils.StringUtil;
import dragonshoard.forestry.core.utils.Translator;

@OnlyIn(Dist.CLIENT)
public class BeeDatabaseTab implements IDatabaseTab<IBee> {

    private static final ITextStyle BINOMIAL = new TextStyleBuilder()
            .color(() -> ColourProperties.INSTANCE.get("gui.beealyzer.binomial"))
            .build();

    private final DatabaseMode mode;

    BeeDatabaseTab(DatabaseMode mode) {
        this.mode = mode;
    }

    @Override
    public DatabaseMode getMode() {
        return mode;
    }

    @Override
    public void createElements(
            IDatabaseElement container,
            IBee bee,
            ItemStack itemStack
    ) {
        EnumBeeType type = BeeManager.beeRoot.getType(itemStack);

        if (type == null) {
            return;
        }

        IAlleleBeeSpecies primarySpecies = bee.getGenome().getPrimary();
        IAlleleBeeSpecies secondarySpecies = bee.getGenome().getSecondary();

        container.label(
                Translator.translateToLocal(
                        "for.gui.database.tab."
                                + (mode == DatabaseMode.ACTIVE ? "active" : "inactive")
                                + "_species.name"
                ),
                GuiElementAlignment.TOP_CENTER,
                GuiElementFactory.DATABASE_TITLE
        );

        container.addLine(
                Translator.translateToLocal("for.gui.species"),
                EnumBeeChromosome.SPECIES
        );

        Function<Boolean, String> climateText = active -> {
            IAlleleSpecies species = active
                    ? primarySpecies
                    : secondarySpecies;

            return AlleleManager.climateHelper.toDisplay(
                    species.getTemperature()
            );
        };

        container.addLine(
                Translator.translateToLocal("for.gui.climate"),
                climateText,
                EnumBeeChromosome.TEMPERATURE_TOLERANCE
        );

        container.addToleranceLine(
                EnumBeeChromosome.TEMPERATURE_TOLERANCE
        );

        container.addLine(
                Translator.translateToLocal("for.gui.humidity"),
                climateText,
                EnumBeeChromosome.HUMIDITY_TOLERANCE
        );

        container.addToleranceLine(
                EnumBeeChromosome.HUMIDITY_TOLERANCE
        );

        container.addLine(
                Translator.translateToLocal("for.gui.lifespan"),
                EnumBeeChromosome.LIFESPAN
        );

        container.addLine(
                Translator.translateToLocal("for.gui.speed"),
                EnumBeeChromosome.SPEED
        );

        container.addLine(
                Translator.translateToLocal("for.gui.pollination"),
                EnumBeeChromosome.FLOWERING
        );

        container.addLine(
                Translator.translateToLocal("for.gui.flowers"),
                EnumBeeChromosome.FLOWER_PROVIDER
        );

        container.addFertilityLine(
                Translator.translateToLocal("for.gui.fertility"),
                EnumBeeChromosome.FERTILITY,
                0
        );

        container.addLine(
                Translator.translateToLocal("for.gui.area"),
                EnumBeeChromosome.TERRITORY
        );

        container.addLine(
                Translator.translateToLocal("for.gui.effect"),
                EnumBeeChromosome.EFFECT
        );

        String yes = Translator.translateToLocal("for.yes");
        String no = Translator.translateToLocal("for.no");

        boolean neverSleeps;

        if (mode == DatabaseMode.ACTIVE) {
            neverSleeps = bee.getGenome().getNeverSleeps();
        } else {
            neverSleeps = ((AlleleBoolean) bee.getGenome().getInactiveAllele(
                    EnumBeeChromosome.NEVER_SLEEPS
            )).getValue();
        }

        String diurnal;
        String nocturnal;

        if (neverSleeps) {
            diurnal = yes;
            nocturnal = yes;
        } else {
            boolean isNocturnal = mode == DatabaseMode.ACTIVE
                    ? primarySpecies.isNocturnal()
                    : secondarySpecies.isNocturnal();

            nocturnal = isNocturnal ? yes : no;
            diurnal = isNocturnal ? no : yes;
        }

        container.addLine(
                Translator.translateToLocal("for.gui.diurnal"),
                diurnal,
                false
        );

        container.addLine(
                Translator.translateToLocal("for.gui.nocturnal"),
                nocturnal,
                false
        );

        Function<Boolean, String> flyer = active -> {
            boolean toleratesRain = active
                    ? bee.getGenome().getToleratesRain()
                    : ((AlleleBoolean) bee.getGenome().getInactiveAllele(
                            EnumBeeChromosome.TOLERATES_RAIN
                    )).getValue();

            return StringUtil.readableBoolean(toleratesRain, yes, no);
        };

        container.addLine(
                Translator.translateToLocal("for.gui.flyer"),
                flyer,
                EnumBeeChromosome.TOLERATES_RAIN
        );

        Function<Boolean, String> cave = active -> {
            boolean caveDwelling = active
                    ? bee.getGenome().getCaveDwelling()
                    : ((AlleleBoolean) bee.getGenome().getInactiveAllele(
                            EnumBeeChromosome.CAVE_DWELLING
                    )).getValue();

            return StringUtil.readableBoolean(caveDwelling, yes, no);
        };

        container.addLine(
                Translator.translateToLocal("for.gui.cave"),
                cave,
                EnumBeeChromosome.CAVE_DWELLING
        );

        if (type == EnumBeeType.PRINCESS || type == EnumBeeType.QUEEN) {
            String displayTextKey = bee.isNatural()
                    ? "for.bees.stock.pristine"
                    : "for.bees.stock.ignoble";

            container.label(
                    Translator.translateToLocal(displayTextKey),
                    GuiElementAlignment.TOP_CENTER,
                    BINOMIAL
            );
        }
    }

    @Override
    public ItemStack getIconStack() {
        return BeeDefinition.MEADOWS.getMemberStack(
                mode == DatabaseMode.ACTIVE
                        ? EnumBeeType.PRINCESS
                        : EnumBeeType.DRONE
        );
    }
}
