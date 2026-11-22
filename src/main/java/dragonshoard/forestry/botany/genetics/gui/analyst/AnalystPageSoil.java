package dragonshoard.forestry.botany.genetics.gui.analyst;


import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.ControlToleranceBar;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.minecraft.control.ControlItemDisplay;
import dragonshoard.forestry.api.botany.gardening.EnumAcidity;
import dragonshoard.forestry.api.botany.gardening.EnumMoisture;
import dragonshoard.forestry.api.botany.genetics.IFlower;
import dragonshoard.forestry.api.genetics.EnumTolerance;
import dragonshoard.forestry.api.genetics.analyst.AnalystConstants;
import dragonshoard.forestry.botany.EnumHelper;
import dragonshoard.forestry.botany.blocks.BlockSoil;
import dragonshoard.forestry.botany.modules.ModuleGardening;
import dragonshoard.forestry.core.genetics.Tolerance;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class AnalystPageSoil extends Control implements ITitledWidget {

    public AnalystPageSoil(IWidget parent, IArea area, IFlower flower) {
        super(parent, area);

        setColor(6697728);

        EnumMoisture moisture = flower.getGenome().getPrimary().getMoisture();
        EnumTolerance moistureTol = flower.getGenome().getToleranceMoisture();

        EnumAcidity pH = flower.getGenome().getPrimary().getPH();
        EnumTolerance pHTol = flower.getGenome().getTolerancePH();

        int y = 4;

        new ControlTextCentered(
            this,
            y,
            ChatFormatting.UNDERLINE + getTitle()
        ).setColor(getColor());

        y += 16;

        new ControlText(
            this,
            new Area(4, y, getWidth() - 8, 14),
            Translator.translateToLocal(AnalystConstants.SOIL_KEY + ".tolerance.moisture"),
            TextJustification.MIDDLE_CENTER
        ).setColor(getColor());

        y += 12;

        createMoisture(this, (getWidth() - 100) / 2, y, 100, 10, moisture, moistureTol);

        y += 16;

        new ControlText(
            this,
            new Area(4, y, getWidth() - 8, 14),
            Translator.translateToLocal(AnalystConstants.SOIL_KEY + ".tolerance.ph"),
            TextJustification.MIDDLE_CENTER
        ).setColor(getColor());

        y += 12;

        createAcidity(this, (getWidth() - 100) / 2, y, 100, 10, pH, pHTol);

        y += 16;

        new ControlText(
            this,
            new Area(4, y, getWidth() - 8, 14),
            Translator.translateToLocal(AnalystConstants.SOIL_KEY + ".recommended"),
            TextJustification.MIDDLE_CENTER
        ).setColor(getColor());

        y += 12;

        EnumMoisture recomMoisture = EnumMoisture.NORMAL;

        boolean canTolNormal = Tolerance.canTolerate(
            moisture, EnumMoisture.NORMAL, moistureTol
        );
        boolean canTolDamp = Tolerance.canTolerate(
            moisture, EnumMoisture.DAMP, moistureTol
        );
        boolean canTolDry = Tolerance.canTolerate(
            moisture, EnumMoisture.DRY, moistureTol
        );

        if (canTolNormal) {
            if (canTolDamp && !canTolDry) {
                recomMoisture = EnumMoisture.DAMP;
            } else if (canTolDry && !canTolDamp) {
                recomMoisture = EnumMoisture.DRY;
            }
        } else {
            if (canTolDamp) {
                recomMoisture = EnumMoisture.DAMP;
            }
            if (canTolDry) {
                recomMoisture = EnumMoisture.DRY;
            }
        }

        EnumAcidity recomPH = EnumAcidity.NEUTRAL;

        boolean canTolNeutral = Tolerance.canTolerate(
            pH, EnumAcidity.NEUTRAL, pHTol
        );
        boolean canTolAcid = Tolerance.canTolerate(
            pH, EnumAcidity.ACID, pHTol
        );
        boolean canTolAlkaline = Tolerance.canTolerate(
            pH, EnumAcidity.ALKALINE, pHTol
        );

        if (canTolNeutral) {
            if (canTolAcid && !canTolAlkaline) {
                recomPH = EnumAcidity.ACID;
            } else if (canTolAlkaline && !canTolAcid) {
                recomPH = EnumAcidity.ALKALINE;
            }
        } else {
            if (canTolAcid) {
                recomPH = EnumAcidity.ACID;
            }
            if (canTolAlkaline) {
                recomPH = EnumAcidity.ALKALINE;
            }
        }

        ItemStack stack = new ItemStack(
            ModuleGardening.soil,
            1
        );
        BlockSoil.applySoilState(stack, recomPH, recomMoisture);

        ControlItemDisplay recomSoil = new ControlItemDisplay(
            this,
            (getWidth() - 24) / 2,
            y,
            24
        );

        recomSoil.setItemStack(stack);
        recomSoil.setTooltip();

        y += 32;

        new ControlText(
            this,
            new Area(4, y, getWidth() - 8, 14),
            Translator.translateToLocal(AnalystConstants.SOIL_KEY + ".other"),
            TextJustification.MIDDLE_CENTER
        ).setColor(getColor());

        y += 12;

        List<ItemStack> stacks = new ArrayList<>();

        for (EnumAcidity acidity : EnumSet.range(
            EnumAcidity.ACID,
            EnumAcidity.ALKALINE
        )) {
            for (EnumMoisture moistureValue : EnumSet.range(
                EnumMoisture.DRY,
                EnumMoisture.DAMP
            )) {
                if (Tolerance.canTolerate(pH, acidity, pHTol)
                    && Tolerance.canTolerate(moisture, moistureValue, moistureTol)
                    && (acidity != recomPH || moistureValue != recomMoisture)) {

                    ItemStack soilStack = new ItemStack(ModuleGardening.soil, 1);
                    BlockSoil.applySoilState(soilStack, acidity, moistureValue);
                    stacks.add(soilStack);
                }
            }
        }

        int soilListWidth = 17 * stacks.size() - 1;
        int soilListX = (getWidth() - soilListWidth) / 2;

        int t = 0;

        for (ItemStack soilStack : stacks) {
            ControlItemDisplay display = new ControlItemDisplay(
                this,
                soilListX + 17 * t++,
                y
            );

            display.setItemStack(soilStack);
            display.setTooltip();
        }
    }

    protected void createMoisture(
        IWidget parent,
        int x,
        int y,
        int w,
        int h,
        EnumMoisture value,
        EnumTolerance tolerance
    ) {
        new MoistureBar(parent, x, y, w, h).setValues(value, tolerance);
    }

    protected void createAcidity(
        IWidget parent,
        int x,
        int y,
        int w,
        int h,
        EnumAcidity value,
        EnumTolerance tolerance
    ) {
        new AcidityBar(parent, x, y, w, h).setValues(value, tolerance);
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(AnalystConstants.SOIL_KEY + ".title");
    }

    private static class MoistureBar extends ControlToleranceBar<EnumMoisture> {

        public MoistureBar(IWidget parent, int x, int y, int w, int h) {
            super(parent, x, y, w, h, EnumMoisture.class);
        }

        @Override
        protected String getName(EnumMoisture value) {
            return EnumHelper.getLocalisedName(value, false);
        }

        @Override
        protected int getColour(EnumMoisture value) {
            return new int[]{13434828, 6737151, 3368703}[value.ordinal()];
        }
    }

    private static class AcidityBar extends ControlToleranceBar<EnumAcidity> {

        public AcidityBar(IWidget parent, int x, int y, int w, int h) {
            super(parent, x, y, w, h, EnumAcidity.class);
        }

        @Override
        protected String getName(EnumAcidity value) {
            return EnumHelper.getLocalisedName(value, false);
        }

        @Override
        protected int getColour(EnumAcidity value) {
            return new int[]{16711782, 65280, 26367}[value.ordinal()];
        }
    }
}