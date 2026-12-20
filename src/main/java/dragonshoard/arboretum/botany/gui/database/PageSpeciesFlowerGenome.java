package dragonshoard.arboretum.botany.gui.database;


import dragonshoard.arboretum.api.botany.BotanyAPI;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerChromosome;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerStage;
import dragonshoard.arboretum.api.botany.genetics.IAlleleFlowerSpecies;
import dragonshoard.arboretum.api.botany.genetics.IFlower;
import dragonshoard.arboretum.api.botany.genetics.IFlowerGenome;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.botany.EnumHelper;
import dragonshoard.arboretum.botany.core.BotanyCore;
import dragonshoard.arboretum.core.gui.controls.ControlText;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.controls.scroll.ControlScrollableContent;
import dragonshoard.arboretum.core.gui.database.DatabaseConstants;
import dragonshoard.arboretum.core.gui.database.DatabaseTab;
import dragonshoard.arboretum.core.gui.database.PageSpecies;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlItemDisplay;
import dragonshoard.core.client.gui.TextJustification;
import dragonshoard.core.util.Translator;
import net.minecraft.world.item.ItemStack;

public class PageSpeciesFlowerGenome extends PageSpecies {

    public PageSpeciesFlowerGenome(IWidget parent, DatabaseTab tab) {
        super(parent, tab);
    }

    @Override
    public void onValueChanged(IAlleleSpecies species) {
        deleteAllChildren();

        IAllele[] template = BotanyAPI.flowerRoot.getTemplate(species.getUID());
        if (template == null) {
            return;
        }

        IFlower flower = BotanyAPI.flowerRoot.templateAsIndividual(template);
        IFlowerGenome genome = flower.getGenome();
        IAlleleFlowerSpecies flowerSpecies = genome.getPrimary();

        int width = 144;
        int height = 176;

        new ControlText(
                this,
                new Area(0, 4, width, 16),
                Translator.translateToLocal(DatabaseConstants.BOTANY_GENOME_KEY + ".title"),
                TextJustification.MIDDLE_CENTER
        );

        ControlScrollableContent scrollable =
                new ControlScrollableContent(this, 4, 20, width - 8, height - 8 - 16, 12);

        Control contents = new Control(scrollable, 0, 0, width - 8 - 12, height - 8 - 16);

        int textWidth = width - 8 - 12;
        int labelWidth = 55;
        int valueWidth = textWidth - 50;
        int y = 0;
        int textHeight = 14;

        new ControlText(contents,
                new Area(0, y, labelWidth, textHeight),
                Translator.translateToLocal(DatabaseConstants.BOTANY_GENOME_KEY + ".temp"),
                TextJustification.MIDDLE_RIGHT);
        new ControlText(contents,
                new Area(labelWidth, y, valueWidth, textHeight),
                flowerSpecies.getTemperature().getName(),
                TextJustification.MIDDLE_LEFT);

        y += textHeight;
        new ControlText(contents,
                new Area(0, y, labelWidth, textHeight),
                Translator.translateToLocal(DatabaseConstants.BOTANY_GENOME_KEY + ".moist"),
                TextJustification.MIDDLE_RIGHT);
        new ControlText(contents,
                new Area(labelWidth, y, valueWidth, textHeight),
                EnumHelper.getLocalisedName(flowerSpecies.getMoisture(), false),
                TextJustification.MIDDLE_LEFT);

        y += textHeight;
        new ControlText(contents,
                new Area(0, y, labelWidth, textHeight),
                Translator.translateToLocal(DatabaseConstants.BOTANY_GENOME_KEY + ".ph"),
                TextJustification.MIDDLE_RIGHT);
        new ControlText(contents,
                new Area(labelWidth, y, valueWidth, textHeight),
                EnumHelper.getLocalisedName(flowerSpecies.getPH(), false),
                TextJustification.MIDDLE_LEFT);

        y += textHeight;
        new ControlText(contents,
                new Area(0, y, labelWidth, textHeight),
                Translator.translateToLocal(DatabaseConstants.BOTANY_GENOME_KEY + ".fertility"),
                TextJustification.MIDDLE_RIGHT);
        new ControlText(contents,
                new Area(labelWidth, y, valueWidth, textHeight),
                genome.getFertility() + "x",
                TextJustification.MIDDLE_LEFT);

        y += textHeight;
        float lifespan = genome.getLifespan() * 68.27f / genome.getAgeChance() / 24000.0f;
        String lifespanValue = String.format("%.2f", lifespan);

        new ControlText(contents,
                new Area(0, y, labelWidth, textHeight),
                Translator.translateToLocal(DatabaseConstants.BOTANY_GENOME_KEY + ".lifespan"),
                TextJustification.MIDDLE_RIGHT);
        new ControlText(contents,
                new Area(labelWidth, y, valueWidth, textHeight),
                Translator.translateToLocalFormatted(DatabaseConstants.BOTANY_GENOME_KEY + ".lifespan.value", lifespanValue),
                TextJustification.MIDDLE_LEFT);

        y += textHeight;
        new ControlText(contents,
                new Area(0, y, labelWidth, textHeight),
                Translator.translateToLocal(DatabaseConstants.BOTANY_GENOME_KEY + ".nectar"),
                TextJustification.MIDDLE_RIGHT);
        new ControlText(contents,
                new Area(labelWidth, y, valueWidth, textHeight),
                genome.getActiveAllele(EnumFlowerChromosome.SAPPINESS).getAlleleName(),
                TextJustification.MIDDLE_LEFT);

        y += textHeight;

        int x = labelWidth;
        int total = 0;

        for (IIndividual individual : BotanyCore.getFlowerRoot().getIndividualTemplates()) {
            if (individual.getGenome().getPrimary() == flowerSpecies) {
                if (total > 0 && total % 3 == 0) {
                    x -= 54;
                    y += 18;
                }

                ItemStack stack = BotanyCore.getFlowerRoot()
                        .getMemberStack(individual, EnumFlowerStage.FLOWER);

                ControlItemDisplay display = new ControlItemDisplay(contents, x, y);
                display.setItemStack(stack);

                total++;
                x += 18;
            }
        }

        int numberOfLines = 1 + (total - 1) / 3;

        new ControlText(
                contents,
                new Area(0, y - (numberOfLines - 1) * 18, labelWidth, 4 + 18 * numberOfLines),
                Translator.translateToLocal(DatabaseConstants.BOTANY_GENOME_KEY + ".varieties"),
                TextJustification.MIDDLE_RIGHT
        );

        y += textHeight;

        contents.setSize(new Point(contents.getSize().xPos(), y));
        scrollable.setScrollableContent(contents);
    }
}