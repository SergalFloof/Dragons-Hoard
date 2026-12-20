package dragonshoard.arboretum.botany.genetics.gui.analyst;

import dragonshoard.arboretum.api.botany.genetics.EnumFlowerChromosome;
import dragonshoard.arboretum.api.botany.genetics.IFlower;
import dragonshoard.arboretum.api.botany.genetics.IFlowerGenome;
import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.ITitledWidget;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.EnumTolerance;
import dragonshoard.arboretum.api.genetics.IAlleleTolerance;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.analyst.AnalystConstants;
import dragonshoard.arboretum.api.genetics.analyst.IAnalystManager;
import dragonshoard.arboretum.api.genetics.analyst.IAnalystPagePlugin;
import dragonshoard.arboretum.api.genetics.analyst.IBiologyPlugin;
import dragonshoard.arboretum.api.genetics.analyst.IClimatePlugin;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.controls.ControlTextCentered;
import dragonshoard.arboretum.core.utils.TimeUtil;
import dragonshoard.core.util.DurationUtil;
import dragonshoard.core.util.Translator;
import net.minecraft.ChatFormatting;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

public class FlowerAnalystPagePlugin implements IAnalystPagePlugin<IFlower> {

    @Override
    public boolean handles(IIndividual individual) {
        return individual instanceof IFlower;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void addAnalystPages(
            IFlower individual,
            IWidget parent,
            IArea pageSize,
            List<ITitledWidget> analystPages,
            IAnalystManager analystManager
    ) {
        analystPages.add(
                analystManager.createClimatePage(
                        parent, pageSize, individual, new ClimatePlugin()
                )
        );

        analystPages.add(new AnalystPageSoil(parent, pageSize, individual));

        analystPages.add(
                analystManager.createBiologyPage(
                        parent, pageSize, individual, new BiologyPlugin()
                )
        );

        analystPages.add(new AnalystPageAppearance(parent, pageSize, individual));
    }

    private static class BiologyPlugin implements IBiologyPlugin<IFlower> {

        @Override
        @OnlyIn(Dist.CLIENT)
        public int addBiologyPages(
                IFlower flower,
                IWidget parent,
                int y,
                IAnalystManager analystManager
        ) {
            y += 10;

            int butterflySpawn = Math.round(
                    Constants.SPAWN_COEFFICIENT
                            / (flower.getGenome().getSappiness() * 0.2f)
            );

            new ControlTextCentered(
                    parent,
                    y,
                    Translator.translateToLocalFormatted(
                            AnalystConstants.BIOLOGY_KEY + ".mothSpawn",
                            DurationUtil.getTimeString(butterflySpawn)
                    )
            ).setColor(parent.getColor());

            y += 30;

            int fertility = flower.getGenome().getFertility();

            float chanceDispersal = 0.8f;
            chanceDispersal += 0.2f * fertility;

            if (chanceDispersal > 1.0f) {
                chanceDispersal = 1.0f;
            }

            float chancePollinate = 0.6f;
            chancePollinate += 0.25f * fertility;

            if (chancePollinate > 1.0f) {
                chancePollinate = 1.0f;
            }

            float maxAge = flower.getMaxAge();
            float ageChance = flower.getGenome().getAgeChance();

            float dispersalTime = Constants.SPAWN_COEFFICIENT / chanceDispersal;
            float pollinateTime = Constants.SPAWN_COEFFICIENT / chancePollinate;

            float lifespan = maxAge * 20.0f * 68.27f / ageChance;

            float floweringLifespan =
                    (maxAge - 1) * 20.0f * 68.27f / ageChance
                            - Constants.SPAWN_COEFFICIENT;

            new ControlTextCentered(
                    parent,
                    y,
                    Translator.translateToLocal(AnalystConstants.BIOLOGY_KEY + ".averageLifespan")
            ).setColor(parent.getColor());

            y += 12;

            new ControlTextCentered(
                    parent,
                    y,
                    ChatFormatting.BOLD + TimeUtil.getMCDayString(lifespan)
            ).setColor(parent.getColor());

            y += 22;

            new ControlTextCentered(
                    parent,
                    y,
                    Translator.translateToLocal(AnalystConstants.BIOLOGY_KEY + ".seedDispersal")
            ).setColor(parent.getColor());

            y += 12;

            new ControlTextCentered(
                    parent,
                    y,
                    ChatFormatting.ITALIC
                            + Translator.translateToLocalFormatted(
                                    AnalystConstants.BIOLOGY_KEY + ".perLifetime",
                                    (int) (floweringLifespan / dispersalTime)
                            )
            ).setColor(parent.getColor());

            y += 22;

            new ControlTextCentered(
                    parent,
                    y,
                    Translator.translateToLocal(AnalystConstants.BIOLOGY_KEY + ".pollination")
            ).setColor(parent.getColor());

            y += 12;

            new ControlTextCentered(
                    parent,
                    y,
                    ChatFormatting.ITALIC
                            + Translator.translateToLocalFormatted(
                                    AnalystConstants.BIOLOGY_KEY + ".perLifetime",
                                    (int) (floweringLifespan / pollinateTime)
                            )
            ).setColor(parent.getColor());

            y += 22;

            return y;
        }
    }

    private static class ClimatePlugin implements IClimatePlugin<IFlower> {

        @Override
        public EnumTolerance getTemperatureTolerance(IFlower flower) {
            IFlowerGenome genome = flower.getGenome();

            IAlleleTolerance tolerance = (IAlleleTolerance) genome.getActiveAllele(
                    EnumFlowerChromosome.TEMPERATURE_TOLERANCE
            );

            return tolerance.getValue();
        }

        @Override
        public EnumTolerance getHumidityTolerance(IFlower flower) {
            return EnumTolerance.BOTH_5;
        }

        @Override
        public boolean showHumiditySection() {
            return false;
        }
    }
}