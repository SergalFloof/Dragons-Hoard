
package dragonshoard.forestry.arboriculture.gui.database;

import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.IFruitProvider;
import dragonshoard.forestry.api.arboriculture.ILeafSpriteProvider;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.controls.scroll.ControlScrollableContent;
import dragonshoard.forestry.core.gui.database.DatabaseTab;
import dragonshoard.forestry.core.gui.database.PageSpecies;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.minecraft.control.ControlItemDisplay;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.core.utils.Translator;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
public class PageSpeciesTreeGenome extends PageSpecies {

    public PageSpeciesTreeGenome(
            final IWidget parent,
            final DatabaseTab tab
    ) {
        super(parent, tab);
    }

    @Override
    public void onValueChanged(final IAlleleSpecies species) {
        this.deleteAllChildren();

        final IAllele[] template =
                TreeManager.treeRoot.getTemplate(species.getUID());

        if (template == null) {
            return;
        }

        final ITree tree =
                TreeManager.treeRoot.templateAsIndividual(template);

        final ITreeGenome genome = tree.getGenome();
        final IAlleleTreeSpecies treeSpecies = genome.getPrimary();

        final int width = 144;
        final int height = 176;

        new ControlText(
                this,
                new Area(0, 4, width, 16),
                this.getValue().toString(),
                TextJustification.MIDDLE_CENTER
        );

        final ControlScrollableContent scrollable =
                new ControlScrollableContent(
                        this,
                        4,
                        20,
                        width - 8,
                        height - 8 - 16,
                        12
                );

        final Control contents = new Control(
                scrollable,
                0,
                0,
                width - 8 - 12,
                height - 8 - 16
        );

        final int textWidth = width - 8 - 12;
        final int labelWidth = 65;
        final int valueWidth = textWidth - 50;

        int y = 0;

        final int textHeight = 14;
        final int itemHeight = 18;

        final IBreedingSystem system =
                ForestryManagerBase.getManager(ManagerGenetics.class)
                        .getSystem(TreeManager.treeRoot);

        new ControlText(
                contents,
                new Area(labelWidth, y, valueWidth, textHeight),
                treeSpecies.getPlantType().toString(),
                TextJustification.MIDDLE_LEFT
        );

        y += textHeight;

        new ControlText(
                contents,
                new Area(0, y, labelWidth, textHeight),
                Translator.translateToLocal(
                        "dragonshoard.forestry.gui.temperature.short"
                ) + " : ",
                TextJustification.MIDDLE_RIGHT
        );

        new ControlText(
                contents,
                new Area(labelWidth, y, valueWidth, textHeight),
                treeSpecies.getTemperature().getName(),
                TextJustification.MIDDLE_LEFT
        );

        y += textHeight;

        final Minecraft minecraft = Minecraft.getInstance();
        final Level level = minecraft.level;

        final ILeafSpriteProvider spriteProvider =
                treeSpecies.getLeafSpriteProvider();

        final ResourceLocation leafLocation =
                spriteProvider.getSprite(false, false);

        final TextureAtlasSprite leafSprite =
        		minecraft.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                        .apply(leafLocation);

        final int leafColour = spriteProvider.getColor(false);

        new ControlText(
                contents,
                new Area(0, y, labelWidth, itemHeight),
                Translator.translateToLocal(
                        "dragonshoard.forestry.gui.database.leaves"
                ) + " : ",
                TextJustification.MIDDLE_RIGHT
        );

        new ControlBlockIconDisplay(
                contents,
                labelWidth,
                y,
                leafSprite
        ).setColor(leafColour);

        final IFruitProvider fruitProvider = genome.getFruitProvider();

        if (level != null) {
            final ResourceLocation fruitLocation =
                    fruitProvider.getSprite(
                            genome,
                            level,
                            BlockPos.ZERO,
                            100
                    );

            if (fruitLocation != null
                    && !treeSpecies.getUID().equals(
                            "dragonshoard.forestry.treeOak"
                    )) {

                final TextureAtlasSprite fruitSprite =
                		minecraft.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                                .apply(fruitLocation);

                final int fruitColour = fruitProvider.getColour(
                        genome,
                        level,
                        BlockPos.ZERO,
                        100
                );

                new ControlBlockIconDisplay(
                        contents,
                        labelWidth,
                        y,
                        fruitSprite
                ).setColor(fruitColour);
            }
        }

        y += itemHeight;

        final Map<ItemStack, Float> products = fruitProvider.getProducts();

        final ItemStack log = treeSpecies.getWoodProvider().getWoodStack();

        if (!log.isEmpty()) {
            new ControlText(
                    contents,
                    new Area(0, y, labelWidth, itemHeight),
                    Translator.translateToLocal(
                            "dragonshoard.forestry.gui.database.log"
                    ) + " : ",
                    TextJustification.MIDDLE_RIGHT
            );

            final ControlItemDisplay display =
                    new ControlItemDisplay(contents, labelWidth, y);

            display.setItemStack(log);
            display.setTooltip();

            y += itemHeight;
        }

        new ControlText(
                contents,
                new Area(0, y, labelWidth, textHeight),
                system.getChromosomeShortName(EnumTreeChromosome.HEIGHT)
                        + " : ",
                TextJustification.MIDDLE_RIGHT
        );

        new ControlText(
                contents,
                new Area(labelWidth, y, valueWidth, textHeight),
                genome.getHeight() + "x",
                TextJustification.MIDDLE_LEFT
        );

        y += textHeight;

        new ControlText(
                contents,
                new Area(0, y, labelWidth, textHeight),
                system.getChromosomeShortName(EnumTreeChromosome.FERTILITY)
                        + " : ",
                TextJustification.MIDDLE_RIGHT
        );

        new ControlText(
                contents,
                new Area(labelWidth, y, valueWidth, textHeight),
                genome.getFertility() + "x",
                TextJustification.MIDDLE_LEFT
        );

        y += textHeight;

        final List<ItemStack> fruits =
                new ArrayList<>(products.keySet());

        if (!fruits.isEmpty()) {
            new ControlText(
                    contents,
                    new Area(0, y, labelWidth, itemHeight),
                    system.getChromosomeShortName(EnumTreeChromosome.FRUITS)
                            + " : ",
                    TextJustification.MIDDLE_RIGHT
            );

            for (final ItemStack fruit : fruits) {
                final ControlItemDisplay display =
                        new ControlItemDisplay(contents, labelWidth, y);

                display.setItemStack(fruit);
                display.setTooltip();

                y += itemHeight;
            }
        }

        new ControlText(
                contents,
                new Area(0, y, labelWidth, textHeight),
                system.getChromosomeShortName(EnumTreeChromosome.YIELD)
                        + " : ",
                TextJustification.MIDDLE_RIGHT
        );

        new ControlText(
                contents,
                new Area(labelWidth, y, valueWidth, textHeight),
                genome.getYield() + "x",
                TextJustification.MIDDLE_LEFT
        );

        y += textHeight;

        new ControlText(
                contents,
                new Area(0, y, labelWidth, textHeight),
                system.getChromosomeShortName(EnumTreeChromosome.SAPPINESS)
                        + " : ",
                TextJustification.MIDDLE_RIGHT
        );

        new ControlText(
                contents,
                new Area(labelWidth, y, valueWidth, textHeight),
                genome.getSappiness() + "x",
                TextJustification.MIDDLE_LEFT
        );

        y += textHeight;

        new ControlText(
                contents,
                new Area(0, y, labelWidth, textHeight),
                system.getChromosomeShortName(EnumTreeChromosome.MATURATION)
                        + " : ",
                TextJustification.MIDDLE_RIGHT
        );

        new ControlText(
                contents,
                new Area(labelWidth, y, valueWidth, textHeight),
                genome.getMaturationTime() + "x",
                TextJustification.MIDDLE_LEFT
        );

        y += textHeight;

        new ControlText(
                contents,
                new Area(0, y, labelWidth, textHeight),
                system.getChromosomeShortName(EnumTreeChromosome.GIRTH)
                        + " : ",
                TextJustification.MIDDLE_RIGHT
        );

        new ControlText(
                contents,
                new Area(labelWidth, y, valueWidth, textHeight),
                genome.getGirth() + "x" + genome.getGirth(),
                TextJustification.MIDDLE_LEFT
        );

        y += textHeight;

        contents.setSize(
                new Point(contents.getSize().xPos(), y)
        );

        scrollable.setScrollableContent(contents);
    }
}
