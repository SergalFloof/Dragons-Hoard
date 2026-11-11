
package dragonshoard.forestry.lepidopterology.genetics;

import java.util.function.Function;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.DatabaseMode;
import dragonshoard.forestry.api.genetics.IAlleleInteger;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IDatabaseTab;
import dragonshoard.forestry.api.gui.GuiElementAlignment;
import dragonshoard.forestry.api.gui.IDatabaseElement;
import dragonshoard.forestry.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.forestry.api.lepidopterology.EnumFlutterType;
import dragonshoard.forestry.api.lepidopterology.IAlleleButterflySpecies;
import dragonshoard.forestry.api.lepidopterology.IButterfly;
import dragonshoard.forestry.core.genetics.GenericRatings;
import dragonshoard.forestry.core.genetics.alleles.AlleleBoolean;
import dragonshoard.forestry.core.gui.elements.GuiElementFactory;
import dragonshoard.forestry.core.utils.StringUtil;
import dragonshoard.forestry.core.utils.Translator;

@OnlyIn(Dist.CLIENT)
public class ButterflyDatabaseTab implements IDatabaseTab<IButterfly> {

    private final DatabaseMode mode;

    ButterflyDatabaseTab(DatabaseMode mode) {
        this.mode = mode;
    }

    @Override
    public DatabaseMode getMode() {
        return mode;
    }

    @Override
    public void createElements(IDatabaseElement database, IButterfly butterfly, ItemStack itemStack) {
        IAlleleButterflySpecies primarySpecies = butterfly.getGenome().getPrimary();
        IAlleleButterflySpecies secondarySpecies = butterfly.getGenome().getSecondary();

        database.label(
                Translator.translateToLocal(
                        "for.gui.database.tab." +
                        (mode == DatabaseMode.ACTIVE ? "active" : "inactive") +
                        "_species.name"
                ),
                GuiElementAlignment.TOP_CENTER,
                GuiElementFactory.DATABASE_TITLE
        );

        database.addLine(
                Translator.translateToLocal("for.gui.species"),
                EnumButterflyChromosome.SPECIES
        );

        database.addLine(
                Translator.translateToLocal("for.gui.size"),
                EnumButterflyChromosome.SIZE
        );

        database.addLine(
                Translator.translateToLocal("for.gui.lifespan"),
                EnumButterflyChromosome.LIFESPAN
        );

        database.addLine(
                Translator.translateToLocal("for.gui.speed"),
                EnumButterflyChromosome.SPEED
        );

        database.addLine(
                Translator.translateToLocal("for.gui.metabolism"),
                (IAlleleInteger allele, Boolean active) ->
                        GenericRatings.rateMetabolism(allele.getValue()),
                EnumButterflyChromosome.METABOLISM
        );

        database.addFertilityLine(
                Translator.translateToLocal("for.gui.fertility"),
                EnumButterflyChromosome.FERTILITY,
                8
        );

        database.addLine(
                Translator.translateToLocal("for.gui.flowers"),
                EnumButterflyChromosome.FLOWER_PROVIDER
        );

        database.addLine(
                Translator.translateToLocal("for.gui.effect"),
                EnumButterflyChromosome.EFFECT
        );

        Function<Boolean, String> toleranceText = active -> {
            IAlleleSpecies species = active ? primarySpecies : secondarySpecies;
            return AlleleManager.climateHelper.toDisplay(species.getTemperature());
        };

        database.addLine(
                Translator.translateToLocal("for.gui.climate"),
                toleranceText,
                EnumButterflyChromosome.TEMPERATURE_TOLERANCE
        );

        database.addToleranceLine(EnumButterflyChromosome.TEMPERATURE_TOLERANCE);

        database.addLine(
                Translator.translateToLocal("for.gui.humidity"),
                toleranceText,
                EnumButterflyChromosome.HUMIDITY_TOLERANCE
        );

        database.addToleranceLine(EnumButterflyChromosome.HUMIDITY_TOLERANCE);

        String yes = Translator.translateToLocal("for.yes");
        String no = Translator.translateToLocal("for.no");

        {
            String diurnalFirst;
            String diurnalSecond;
            String nocturnalFirst;
            String nocturnalSecond;

            if (butterfly.getGenome().getNocturnal()) {
                nocturnalFirst = diurnalFirst = yes;
            } else {
                nocturnalFirst = butterfly.getGenome().getPrimary().isNocturnal() ? yes : no;
                diurnalFirst = !butterfly.getGenome().getPrimary().isNocturnal() ? yes : no;
            }

            if (((AlleleBoolean) butterfly.getGenome()
                    .getInactiveAllele(EnumButterflyChromosome.NOCTURNAL)).getValue()) {
                nocturnalSecond = diurnalSecond = yes;
            } else {
                nocturnalSecond = butterfly.getGenome().getSecondary().isNocturnal() ? yes : no;
                diurnalSecond = !butterfly.getGenome().getSecondary().isNocturnal() ? yes : no;
            }

            database.addLine(
                    Translator.translateToLocal("for.gui.diurnal"),
                    (Boolean active) -> active ? diurnalFirst : diurnalSecond,
                    false
            );

            database.addLine(
                    Translator.translateToLocal("for.gui.nocturnal"),
                    (Boolean active) -> active ? nocturnalFirst : nocturnalSecond,
                    false
            );
        }

        Function<Boolean, String> flyer = active ->
                StringUtil.readableBoolean(
                        active
                                ? butterfly.getGenome().getTolerantFlyer()
                                : ((AlleleBoolean) butterfly.getGenome()
                                        .getInactiveAllele(EnumButterflyChromosome.TOLERANT_FLYER)).getValue(),
                        yes,
                        no
                );

        database.addLine(
                Translator.translateToLocal("for.gui.flyer"),
                flyer,
                EnumButterflyChromosome.TOLERANT_FLYER
        );

        Function<Boolean, String> fireResist = active ->
                StringUtil.readableBoolean(
                        active
                                ? butterfly.getGenome().getFireResist()
                                : ((AlleleBoolean) butterfly.getGenome()
                                        .getInactiveAllele(EnumButterflyChromosome.FIRE_RESIST)).getValue(),
                        yes,
                        no
                );

        database.addLine(
                Translator.translateToLocal("for.gui.fireresist"),
                fireResist,
                EnumButterflyChromosome.FIRE_RESIST
        );
    }

    
    @Override
    public ItemStack getIconStack() {
        return ButterflyDefinition.BlueWing.getMemberStack(
                mode == DatabaseMode.ACTIVE
                        ? EnumFlutterType.BUTTERFLY
                        : EnumFlutterType.CATERPILLAR
        );
    }

}
