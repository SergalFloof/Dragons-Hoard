package dragonshoard.forestry.botany.genetics;


import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.api.botany.BotanyAPI;
import dragonshoard.forestry.api.botany.genetics.EnumFlowerChromosome;
import dragonshoard.forestry.api.botany.genetics.EnumFlowerStage;
import dragonshoard.forestry.api.botany.genetics.IFlower;
import dragonshoard.forestry.api.genetics.IAlleleInteger;
import dragonshoard.forestry.api.genetics.IAlyzerPlugin;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// TODO: Write flower analyzer plugin.

public class FlowerAlyzerPlugin implements IAlyzerPlugin {

    public static final FlowerAlyzerPlugin INSTANCE = new FlowerAlyzerPlugin();

    public static final int COLUMN_0 = 12;
    public static final int COLUMN_1 = 90;
    public static final int COLUMN_2 = 155;

    private static final EnumFlowerChromosome[] FIRST_PAGE_CHROMOSOME = {
            EnumFlowerChromosome.SPECIES,
            EnumFlowerChromosome.SAPPINESS,
            EnumFlowerChromosome.TERRITORY,
            EnumFlowerChromosome.FERTILITY,
            EnumFlowerChromosome.EFFECT,
            EnumFlowerChromosome.LIFESPAN
    };

    private static final EnumFlowerChromosome[] SECOND_PAGE_COLOR_CHROMOSOME = {
            EnumFlowerChromosome.PRIMARY,
            EnumFlowerChromosome.SECONDARY,
            EnumFlowerChromosome.STEM
    };

    private static final EnumFlowerChromosome[] SECOND_PAGE_TOLERANCE_CHROMOSOME = {
            EnumFlowerChromosome.TEMPERATURE_TOLERANCE,
            EnumFlowerChromosome.HUMIDITY_TOLERANCE,
            EnumFlowerChromosome.PH_TOLERANCE
    };

    private static final int ROW_SIZE = 12;
    private static final int MARGIN = 10;

    private int lastTopOffset;
    private int guiLeft;
    private int guiTop;

    private final Map<String, ItemStack> iconStacks = new HashMap<>();

    public FlowerAlyzerPlugin() {
        for (FlowerDefinition definition : FlowerDefinition.values()) {
            iconStacks.put(
                    definition.getSpecies().getUID(),
                    definition.getMemberStack(EnumFlowerStage.FLOWER)
            );
        }
    }

    @OnlyIn(Dist.CLIENT)
    public void drawLine(Screen gui, int xOffset, String message, int color) {
        GuiGraphics graphics = RenderUtil.getGuiGraphics();

        if (graphics != null) {
            graphics.drawString(
                    Minecraft.getInstance().font,
                    message,
                    guiLeft + xOffset,
                    guiTop + lastTopOffset + MARGIN,
                    color
            );
        }
    }

    @OnlyIn(Dist.CLIENT)
    public void drawChromosome(
            Screen gui,
            EnumFlowerChromosome chromosome,
            IFlower flower
    ) {
        drawLine(
                gui,
                COLUMN_0,
                Translator.translateToLocal(String.format(
                        "%s.flowers.chromosome.%s.short",
                        Constants.BOTANY_MOD_ID,
                        chromosome.getName()
                )),
                0xEEEEEE
        );

        drawLine(
                gui,
                COLUMN_1,
                Translator.translateToLocal(
                        flower.getGenome().getActiveAllele(chromosome).getUnlocalizedName()
                ),
                0xEEEEEE
        );

        drawLine(
                gui,
                COLUMN_2,
                Translator.translateToLocal(
                        flower.getGenome().getInactiveAllele(chromosome).getUnlocalizedName()
                ),
                0xEEEEEE
        );

        lastTopOffset += ROW_SIZE;
    }

    public void newLine() {
        lastTopOffset += ROW_SIZE;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawAnalyticsPage1(Screen gui, ItemStack itemStack) {
        lastTopOffset = 10;
        guiLeft = (gui.width - 246) / 2;
        guiTop = (gui.height - 238) / 2;

        IFlower flower = BotanyAPI.flowerRoot.getMember(itemStack);

        if (flower == null) {
            return;
        }

        ItemStack renderPrimary = iconStacks.get(
                flower.getGenome().getPrimary().getUID()
        );

        ItemStack renderSecondary = iconStacks.get(
                flower.getGenome().getSecondary().getUID()
        );

        GuiGraphics graphics = RenderUtil.getGuiGraphics();

        if (graphics != null) {
            graphics.drawString(
                    Minecraft.getInstance().font,
                    "Active",
                    guiLeft + 10 + COLUMN_1,
                    guiTop + 10,
                    0xFFFFFF
            );

            graphics.drawString(
                    Minecraft.getInstance().font,
                    "Inactive",
                    guiLeft + 10 + COLUMN_2,
                    guiTop + 10,
                    0xFFFFFF
            );
        }

        if (renderPrimary != null && renderSecondary != null) {
            RenderUtil.drawItem(
                    new Point(guiLeft + 10 + COLUMN_1, guiTop + 10 + ROW_SIZE),
                    renderPrimary
            );

            RenderUtil.drawItem(
                    new Point(guiLeft + 10 + COLUMN_2, guiTop + 10 + ROW_SIZE),
                    renderSecondary
            );
        }

        guiTop += ROW_SIZE * 3;

        for (EnumFlowerChromosome chromosome : FIRST_PAGE_CHROMOSOME) {
            drawChromosome(gui, chromosome, flower);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawAnalyticsPage2(Screen gui, ItemStack itemStack) {
        lastTopOffset = 0;
        guiLeft = (gui.width - 246) / 2;
        guiTop = (gui.height - 238) / 2;

        IFlower flower = BotanyAPI.flowerRoot.getMember(itemStack);

        if (flower == null) {
            return;
        }

        for (EnumFlowerChromosome chromosome : SECOND_PAGE_COLOR_CHROMOSOME) {
            drawChromosome(gui, chromosome, flower);

            RenderUtil.drawSolidRect(
                    new Area(
                            guiLeft + COLUMN_1,
                            guiTop + lastTopOffset + MARGIN,
                            50,
                            10
                    ),
                    ((IAlleleInteger) flower.getGenome()
                            .getActiveAllele(chromosome)).getValue()
            );

            RenderUtil.drawSolidRect(
                    new Area(
                            guiLeft + COLUMN_2,
                            guiTop + lastTopOffset + MARGIN,
                            50,
                            10
                    ),
                    ((IAlleleInteger) flower.getGenome()
                            .getInactiveAllele(chromosome)).getValue()
            );

            newLine();
        }

        for (EnumFlowerChromosome chromosome : SECOND_PAGE_TOLERANCE_CHROMOSOME) {
            drawChromosome(gui, chromosome, flower);
            newLine();
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawAnalyticsPage3(Screen gui, ItemStack itemStack) {
        // TODO: Soil information.
    }

    @Override
    public Map<String, ItemStack> getIconStacks() {
        return iconStacks;
    }

    @Override
    public List<String> getHints() {
        return Collections.emptyList();
    }
}