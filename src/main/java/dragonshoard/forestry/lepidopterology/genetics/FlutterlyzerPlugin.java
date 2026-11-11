
package dragonshoard.forestry.lepidopterology.genetics;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAlleleFlowers;
import dragonshoard.forestry.api.genetics.IAlleleInteger;
import dragonshoard.forestry.api.genetics.IAlleleTolerance;
import dragonshoard.forestry.api.genetics.IAlyzerPlugin;
import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.forestry.api.lepidopterology.IAlleleButterflySpecies;
import dragonshoard.forestry.api.lepidopterology.IButterfly;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.genetics.GenericRatings;
import dragonshoard.forestry.core.genetics.alleles.AlleleBoolean;
import dragonshoard.forestry.core.gui.GuiAlyzer;
import dragonshoard.forestry.core.gui.TextLayoutHelper;
import dragonshoard.forestry.core.gui.widgets.ItemStackWidget;
import dragonshoard.forestry.core.utils.StringUtil;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.lepidopterology.ModuleLepidopterology;
import dragonshoard.forestry.registration.ItemRegistration;

@OnlyIn(Dist.CLIENT)
public class FlutterlyzerPlugin implements IAlyzerPlugin {

    public static final FlutterlyzerPlugin INSTANCE =
            new FlutterlyzerPlugin();

    protected final Map<String, ItemStack> iconStacks = new HashMap<>();

    private FlutterlyzerPlugin() {
        NonNullList<ItemStack> butterflyList = NonNullList.create();

        ItemRegistration.BUTTERFLY_GE.get()
        .addCreativeItems(butterflyList, false);

        for (ItemStack butterflyStack : butterflyList) {
            IAlleleButterflySpecies species =
                    ButterflyGenome.getSpecies(butterflyStack);

            iconStacks.put(species.getUID(), butterflyStack);
        }
    }

    @Override
    public void drawAnalyticsPage1(Screen screen, ItemStack itemStack) {
        if (!(screen instanceof GuiAlyzer guiAlyzer)) {
            return;
        }

        IButterfly butterfly =
                ButterflyManager.butterflyRoot.getMember(itemStack);

        if (butterfly == null) {
            return;
        }

        TextLayoutHelper textLayout = guiAlyzer.getTextLayout();

        textLayout.startPage(
                GuiAlyzer.COLUMN_0,
                GuiAlyzer.COLUMN_1,
                GuiAlyzer.COLUMN_2
        );

        textLayout.drawLine(
                Translator.translateToLocal("for.gui.active"),
                GuiAlyzer.COLUMN_1
        );

        textLayout.drawLine(
                Translator.translateToLocal("for.gui.inactive"),
                GuiAlyzer.COLUMN_2
        );

        textLayout.newLine();
        textLayout.newLine();

        guiAlyzer.drawSpeciesRow(
                Translator.translateToLocal("for.gui.species"),
                butterfly,
                EnumButterflyChromosome.SPECIES,
                null,
                null
        );

        textLayout.newLine();

        guiAlyzer.drawRow(
                Translator.translateToLocal("for.gui.size"),
                butterfly.getGenome().getActiveAllele(
                        EnumButterflyChromosome.SIZE
                ).getAlleleName(),
                butterfly.getGenome().getInactiveAllele(
                        EnumButterflyChromosome.SIZE
                ).getAlleleName(),
                butterfly,
                EnumButterflyChromosome.SIZE
        );

        textLayout.newLine();

        guiAlyzer.drawRow(
                Translator.translateToLocal("for.gui.lifespan"),
                butterfly.getGenome().getActiveAllele(
                        EnumButterflyChromosome.LIFESPAN
                ).getAlleleName(),
                butterfly.getGenome().getInactiveAllele(
                        EnumButterflyChromosome.LIFESPAN
                ).getAlleleName(),
                butterfly,
                EnumButterflyChromosome.LIFESPAN
        );

        textLayout.newLine();

        guiAlyzer.drawRow(
                Translator.translateToLocal("for.gui.speed"),
                butterfly.getGenome().getActiveAllele(
                        EnumButterflyChromosome.SPEED
                ).getAlleleName(),
                butterfly.getGenome().getInactiveAllele(
                        EnumButterflyChromosome.SPEED
                ).getAlleleName(),
                butterfly,
                EnumButterflyChromosome.SPEED
        );

        textLayout.newLine();

        guiAlyzer.drawRow(
                Translator.translateToLocal("for.gui.metabolism"),
                GenericRatings.rateMetabolism(
                        butterfly.getGenome().getMetabolism()
                ),
                GenericRatings.rateMetabolism(
                        ((IAlleleInteger) butterfly.getGenome()
                                .getInactiveAllele(
                                        EnumButterflyChromosome.METABOLISM
                                )).getValue()
                ),
                butterfly,
                EnumButterflyChromosome.METABOLISM
        );

        textLayout.newLine();

        textLayout.drawLine(
                Translator.translateToLocal("for.gui.fertility"),
                GuiAlyzer.COLUMN_0
        );

        guiAlyzer.drawFertilityInfo(
                butterfly.getGenome().getFertility(),
                GuiAlyzer.COLUMN_1,
                guiAlyzer.getColorCoding(
                        butterfly.getGenome()
                                .getActiveAllele(
                                        EnumButterflyChromosome.FERTILITY
                                )
                                .isDominant()
                ),
                8
        );

        guiAlyzer.drawFertilityInfo(
                ((IAlleleInteger) butterfly.getGenome()
                        .getInactiveAllele(
                                EnumButterflyChromosome.FERTILITY
                        )).getValue(),
                GuiAlyzer.COLUMN_2,
                guiAlyzer.getColorCoding(
                        butterfly.getGenome()
                                .getInactiveAllele(
                                        EnumButterflyChromosome.FERTILITY
                                )
                                .isDominant()
                ),
                8
        );

        textLayout.newLine();

        guiAlyzer.drawRow(
                Translator.translateToLocal("for.gui.flowers"),
                butterfly.getGenome().getFlowerProvider().getDescription(),
                ((IAlleleFlowers) butterfly.getGenome()
                        .getInactiveAllele(
                                EnumButterflyChromosome.FLOWER_PROVIDER
                        )).getProvider().getDescription(),
                butterfly,
                EnumButterflyChromosome.FLOWER_PROVIDER
        );

        textLayout.newLine();

        guiAlyzer.drawRow(
                Translator.translateToLocal("for.gui.effect"),
                butterfly.getGenome().getEffect().getAlleleName(),
                butterfly.getGenome().getInactiveAllele(
                        EnumButterflyChromosome.EFFECT
                ).getAlleleName(),
                butterfly,
                EnumButterflyChromosome.EFFECT
        );

        textLayout.newLine();
        textLayout.endPage();
    }

    @Override
    public void drawAnalyticsPage2(Screen screen, ItemStack itemStack) {
        if (!(screen instanceof GuiAlyzer guiAlyzer)) {
            return;
        }

        IButterfly butterfly =
                ButterflyManager.butterflyRoot.getMember(itemStack);

        if (butterfly == null) {
            return;
        }

        TextLayoutHelper textLayout = guiAlyzer.getTextLayout();

        textLayout.startPage(
                GuiAlyzer.COLUMN_0,
                GuiAlyzer.COLUMN_1,
                GuiAlyzer.COLUMN_2
        );

        textLayout.drawLine(
                Translator.translateToLocal("for.gui.active"),
                GuiAlyzer.COLUMN_1
        );

        textLayout.drawLine(
                Translator.translateToLocal("for.gui.inactive"),
                GuiAlyzer.COLUMN_2
        );

        textLayout.newLine();
        textLayout.newLine();

        guiAlyzer.drawRow(
                Translator.translateToLocal("for.gui.climate"),
                AlleleManager.climateHelper.toDisplay(
                        butterfly.getGenome().getPrimary().getTemperature()
                ),
                AlleleManager.climateHelper.toDisplay(
                        butterfly.getGenome().getSecondary().getTemperature()
                ),
                butterfly,
                EnumButterflyChromosome.SPECIES
        );

        textLayout.newLine();

        IAlleleTolerance tempToleranceActive =
                (IAlleleTolerance) butterfly.getGenome().getActiveAllele(
                        EnumButterflyChromosome.TEMPERATURE_TOLERANCE
                );

        IAlleleTolerance tempToleranceInactive =
                (IAlleleTolerance) butterfly.getGenome().getInactiveAllele(
                        EnumButterflyChromosome.TEMPERATURE_TOLERANCE
                );

        textLayout.drawLine(
                "  " + Translator.translateToLocal("for.gui.tolerance"),
                GuiAlyzer.COLUMN_0
        );

        guiAlyzer.drawToleranceInfo(
                tempToleranceActive,
                GuiAlyzer.COLUMN_1
        );

        guiAlyzer.drawToleranceInfo(
                tempToleranceInactive,
                GuiAlyzer.COLUMN_2
        );

        textLayout.newLine();

        guiAlyzer.drawRow(
                Translator.translateToLocal("for.gui.humidity"),
                AlleleManager.climateHelper.toDisplay(
                        butterfly.getGenome().getPrimary().getHumidity()
                ),
                AlleleManager.climateHelper.toDisplay(
                        butterfly.getGenome().getSecondary().getHumidity()
                ),
                butterfly,
                EnumButterflyChromosome.SPECIES
        );

        textLayout.newLine();

        IAlleleTolerance humidToleranceActive =
                (IAlleleTolerance) butterfly.getGenome().getActiveAllele(
                        EnumButterflyChromosome.HUMIDITY_TOLERANCE
                );

        IAlleleTolerance humidToleranceInactive =
                (IAlleleTolerance) butterfly.getGenome().getInactiveAllele(
                        EnumButterflyChromosome.HUMIDITY_TOLERANCE
                );

        textLayout.drawLine(
                "  " + Translator.translateToLocal("for.gui.tolerance"),
                GuiAlyzer.COLUMN_0
        );

        guiAlyzer.drawToleranceInfo(
                humidToleranceActive,
                GuiAlyzer.COLUMN_1
        );

        guiAlyzer.drawToleranceInfo(
                humidToleranceInactive,
                GuiAlyzer.COLUMN_2
        );

        textLayout.newLine();
        textLayout.newLine();

        String yes = Translator.translateToLocal("for.yes");
        String no = Translator.translateToLocal("for.no");

        String diurnal0;
        String diurnal1;
        String nocturnal0;
        String nocturnal1;

        if (butterfly.getGenome().getNocturnal()) {
            nocturnal0 = diurnal0 = yes;
        } else {
            nocturnal0 = butterfly.getGenome().getPrimary().isNocturnal()
                    ? yes : no;

            diurnal0 = !butterfly.getGenome().getPrimary().isNocturnal()
                    ? yes : no;
        }

        if (((AlleleBoolean) butterfly.getGenome().getInactiveAllele(
                EnumButterflyChromosome.NOCTURNAL
        )).getValue()) {
            nocturnal1 = diurnal1 = yes;
        } else {
            nocturnal1 = butterfly.getGenome().getSecondary().isNocturnal()
                    ? yes : no;

            diurnal1 = !butterfly.getGenome().getSecondary().isNocturnal()
                    ? yes : no;
        }

        textLayout.drawLine(
                Translator.translateToLocal("for.gui.diurnal"),
                GuiAlyzer.COLUMN_0
        );

        textLayout.drawLine(
                diurnal0,
                GuiAlyzer.COLUMN_1,
                guiAlyzer.getColorCoding(false)
        );

        textLayout.drawLine(
                diurnal1,
                GuiAlyzer.COLUMN_2,
                guiAlyzer.getColorCoding(false)
        );

        textLayout.newLine();

        textLayout.drawLine(
                Translator.translateToLocal("for.gui.nocturnal"),
                GuiAlyzer.COLUMN_0
        );

        textLayout.drawLine(
                nocturnal0,
                GuiAlyzer.COLUMN_1,
                guiAlyzer.getColorCoding(false)
        );

        textLayout.drawLine(
                nocturnal1,
                GuiAlyzer.COLUMN_2,
                guiAlyzer.getColorCoding(false)
        );

        textLayout.newLine();

        String primary = StringUtil.readableBoolean(
                butterfly.getGenome().getTolerantFlyer(),
                yes,
                no
        );

        String secondary = StringUtil.readableBoolean(
                ((AlleleBoolean) butterfly.getGenome().getInactiveAllele(
                        EnumButterflyChromosome.TOLERANT_FLYER
                )).getValue(),
                yes,
                no
        );

        guiAlyzer.drawRow(
                Translator.translateToLocal("for.gui.flyer"),
                primary,
                secondary,
                butterfly,
                EnumButterflyChromosome.TOLERANT_FLYER
        );

        textLayout.newLine();

        primary = StringUtil.readableBoolean(
                butterfly.getGenome().getFireResist(),
                yes,
                no
        );

        secondary = StringUtil.readableBoolean(
                ((AlleleBoolean) butterfly.getGenome().getInactiveAllele(
                        EnumButterflyChromosome.FIRE_RESIST
                )).getValue(),
                yes,
                no
        );

        guiAlyzer.drawRow(
                Translator.translateToLocal("for.gui.fireresist"),
                primary,
                secondary,
                butterfly,
                EnumButterflyChromosome.FIRE_RESIST
        );

        textLayout.endPage();
    }

    @Override
    public void drawAnalyticsPage3(Screen screen, ItemStack itemStack) {
        if (!(screen instanceof GuiAlyzer guiAlyzer)) {
            return;
        }

        IButterfly butterfly =
                ButterflyManager.butterflyRoot.getMember(itemStack);

        if (butterfly == null) {
            return;
        }

        TextLayoutHelper textLayout = guiAlyzer.getTextLayout();

        textLayout.startPage(
                GuiAlyzer.COLUMN_0,
                GuiAlyzer.COLUMN_1,
                GuiAlyzer.COLUMN_2
        );

        textLayout.drawLine(
                Translator.translateToLocal("for.gui.loot.butterfly") + ":",
                GuiAlyzer.COLUMN_0
        );

        textLayout.newLine();

        int x = GuiAlyzer.COLUMN_0;

        for (ItemStack stack : butterfly.getGenome().getPrimary()
                .getButterflyLoot().keySet()) {

            guiAlyzer.getWidgetManager().add(
                    new ItemStackWidget(
                            guiAlyzer.getWidgetManager(),
                            x,
                            textLayout.getLineY(),
                            stack
                    )
            );

            x += 18;

            if (x > 148) {
                x = GuiAlyzer.COLUMN_0;
                textLayout.newLine();
            }
        }

        textLayout.newLine();
        textLayout.newLine();

        textLayout.drawLine(
                Translator.translateToLocal("for.gui.loot.caterpillar") + ":",
                GuiAlyzer.COLUMN_0
        );

        textLayout.newLine();

        x = GuiAlyzer.COLUMN_0;

        for (ItemStack stack : butterfly.getGenome().getPrimary()
                .getCaterpillarLoot().keySet()) {

            guiAlyzer.getWidgetManager().add(
                    new ItemStackWidget(
                            guiAlyzer.getWidgetManager(),
                            x,
                            textLayout.getLineY(),
                            stack
                    )
            );

            x += 18;

            if (x > 148) {
                x = GuiAlyzer.COLUMN_0;
                textLayout.newLine();
            }
        }

        textLayout.newLine();
        textLayout.newLine();

        textLayout.drawLine(
                Translator.translateToLocal("for.gui.loot.cocoon") + ":",
                GuiAlyzer.COLUMN_0
        );

        textLayout.newLine();

        x = GuiAlyzer.COLUMN_0;

        for (ItemStack stack : butterfly.getGenome().getCocoon()
                .getCocoonLoot().keySet()) {

            guiAlyzer.getWidgetManager().add(
                    new ItemStackWidget(
                            guiAlyzer.getWidgetManager(),
                            x,
                            textLayout.getLineY(),
                            stack
                    )
            );

            x += 18;

            if (x > 148) {
                x = GuiAlyzer.COLUMN_0;
                textLayout.newLine();
            }
        }

        textLayout.endPage();
    }

    @Override
    public Map<String, ItemStack> getIconStacks() {
        return iconStacks;
    }

    @Override
    public List<String> getHints() {
        return Config.hints.get("flutterlyzer");
    }
}
