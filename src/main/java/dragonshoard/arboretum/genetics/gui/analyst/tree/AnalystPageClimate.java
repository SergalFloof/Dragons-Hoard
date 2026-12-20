
package dragonshoard.arboretum.genetics.gui.analyst.tree;

import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.ITitledWidget;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.EnumTolerance;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.analyst.AnalystConstants;
import dragonshoard.arboretum.api.genetics.analyst.IClimatePlugin;
import dragonshoard.arboretum.core.genetics.Tolerance;
import dragonshoard.arboretum.core.gui.controls.ControlText;
import dragonshoard.arboretum.core.gui.controls.ControlTextCentered;
import dragonshoard.arboretum.core.gui.controls.ControlToleranceBar;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.genetics.gui.analyst.ControlBiome;
import dragonshoard.core.client.gui.TextJustification;
import dragonshoard.core.util.Translator;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public class AnalystPageClimate<T extends IIndividual> extends Control implements ITitledWidget {

    public AnalystPageClimate(
            IWidget parent,
            IArea area,
            T ind,
            IClimatePlugin<T> plugin
    ) {
        super(parent, area);

        setColor(26163);

        EnumTemperature temp = ind.getGenome().getPrimary().getTemperature();
        EnumTolerance tempTol = plugin.getTemperatureTolerance(ind);
        EnumHumidity humid = ind.getGenome().getPrimary().getHumidity();
        EnumTolerance humidTol = plugin.getHumidityTolerance(ind);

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
                Translator.translateToLocal(AnalystConstants.CLIMATE_KEY + ".temp"),
                TextJustification.MIDDLE_CENTER
        ).setColor(getColor());

        y += 12;

        createTemperatureBar(
                this,
                (getWidth() - 100) / 2,
                y,
                100,
                10,
                temp,
                tempTol
        );

        y += 16;

        if (plugin.showHumiditySection()) {
            new ControlText(
                    this,
                    new Area(4, y, getWidth() - 8, 14),
                    Translator.translateToLocal(AnalystConstants.CLIMATE_KEY + ".hum"),
                    TextJustification.MIDDLE_CENTER
            ).setColor(getColor());

            y += 12;

            createHumidity(
                    this,
                    (getWidth() - 100) / 2,
                    y,
                    100,
                    10,
                    humid,
                    humidTol
            );

            y += 16;
        }

        new ControlText(
                this,
                new Area(4, y, getWidth() - 8, 14),
                Translator.translateToLocal(AnalystConstants.CLIMATE_KEY + ".biomes"),
                TextJustification.MIDDLE_CENTER
        ).setColor(getColor());

        y += 12;

        List<Biome> biomes = new ArrayList<>();

        for (Biome biome : ForgeRegistries.BIOMES.getValues()) {
            ResourceLocation biomeKey = ForgeRegistries.BIOMES.getKey(biome);

            if (biomeKey == null
                    || biomeKey.equals(Biomes.FROZEN_OCEAN.location())
                    || !Tolerance.canTolerate(
                            temp,
                            EnumTemperature.getFromBiome(biome),
                            tempTol
                    )
                    || !Tolerance.canTolerate(
                            humid,
                            EnumHumidity.getFromValue(biome.getModifiedClimateSettings().downfall()),
                            humidTol
                    )) {
                continue;
            }

            boolean match = false;

            for (Biome existingBiome : biomes) {
                ResourceLocation existingKey =
                        ForgeRegistries.BIOMES.getKey(existingBiome);

                if (existingKey != null
                        && biomeKey.getPath().contains(existingKey.getPath())
                        && EnumHumidity.getFromValue(
                                existingBiome.getModifiedClimateSettings().downfall()
                        		)
                                == EnumHumidity.getFromValue(
                                        biome.getModifiedClimateSettings().downfall()
                                		)
                        && EnumTemperature.getFromBiome(existingBiome)
                                == EnumTemperature.getFromBiome(biome)) {
                    match = true;
                    break;
                }
            }

            if (!match) {
                biomes.add(biome);
            }
        }

        int maxBiomePerLine = (getWidth() + 2 - 16) / 18;
        int biomeListX =
                (getWidth() - (Math.min(maxBiomePerLine, biomes.size()) * 18 - 2)) / 2;

        int dx = 0;
        int dy = 0;

        for (Biome biome : biomes) {
            new ControlBiome(
                    this,
                    biomeListX + dx,
                    y + dy,
                    16,
                    16,
                    biome
            );

            dx += 18;

            if (dx >= 18 * maxBiomePerLine) {
                dx = 0;
                dy += 18;
            }
        }

        setSize(new Point(getWidth(), y + dy + 18 + 8));
    }

    protected void createTemperatureBar(
            IWidget parent,
            int x,
            int y,
            int w,
            int h,
            EnumTemperature value,
            EnumTolerance tolerance
    ) {
        new TemperatureBar(parent, x, y, w, h).setValues(value, tolerance);
    }

    protected void createHumidity(
            IWidget parent,
            int x,
            int y,
            int w,
            int h,
            EnumHumidity value,
            EnumTolerance tolerance
    ) {
        new HumidityBar(parent, x, y, w, h).setValues(value, tolerance);
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(AnalystConstants.CLIMATE_KEY + ".title");
    }

    private static class TemperatureBar extends ControlToleranceBar<EnumTemperature> {

        public TemperatureBar(
                IWidget parent,
                int x,
                int y,
                int w,
                int h
        ) {
            super(parent, x, y, w, h, EnumTemperature.class);
        }

        @Override
        protected String getName(EnumTemperature value) {
            return value.name;
        }

        @Override
        protected int getColour(EnumTemperature value) {
            return new int[]{
                    65531,
                    7912447,
                    5242672,
                    16776960,
                    16753152,
                    16711680
            }[value.ordinal() - 1];
        }
    }

    private static class HumidityBar extends ControlToleranceBar<EnumHumidity> {

        public HumidityBar(
                IWidget parent,
                int x,
                int y,
                int w,
                int h
        ) {
            super(parent, x, y, w, h, EnumHumidity.class);
        }

        @Override
        protected String getName(EnumHumidity value) {
            return value.name;
        }

        @Override
        protected int getColour(EnumHumidity value) {
            return new int[]{
                    16770979,
                    1769216,
                    3177727
            }[value.ordinal()];
        }
    }
}
