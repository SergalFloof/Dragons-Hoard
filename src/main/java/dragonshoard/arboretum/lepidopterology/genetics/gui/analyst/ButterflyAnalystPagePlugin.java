
package dragonshoard.arboretum.lepidopterology.genetics.gui.analyst;

import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.ITitledWidget;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.EnumTolerance;
import dragonshoard.arboretum.api.genetics.IAlleleTolerance;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.analyst.AnalystConstants;
import dragonshoard.arboretum.api.genetics.analyst.IAnalystIcons;
import dragonshoard.arboretum.api.genetics.analyst.IAnalystManager;
import dragonshoard.arboretum.api.genetics.analyst.IAnalystPagePlugin;
import dragonshoard.arboretum.api.genetics.analyst.IBehaviourPlugin;
import dragonshoard.arboretum.api.genetics.analyst.IBiologyPlugin;
import dragonshoard.arboretum.api.genetics.analyst.IClimatePlugin;
import dragonshoard.arboretum.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.arboretum.api.lepidopterology.IAlleleButterflyEffect;
import dragonshoard.arboretum.api.lepidopterology.IButterfly;
import dragonshoard.arboretum.api.lepidopterology.IButterflyGenome;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.controls.ControlText;
import dragonshoard.arboretum.core.gui.controls.ControlTextCentered;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlIconDisplay;
import dragonshoard.arboretum.core.utils.TimeUtil;
import dragonshoard.arboretum.genetics.Genetics;
import dragonshoard.core.client.gui.TextJustification;
import dragonshoard.core.util.DurationUtil;
import dragonshoard.core.util.Translator;
import net.minecraft.ChatFormatting;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

public class ButterflyAnalystPagePlugin implements IAnalystPagePlugin<IButterfly> {

    @Override
    public boolean handles(IIndividual individual) {
        return individual instanceof IButterfly;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void addAnalystPages(
            IButterfly individual,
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

        analystPages.add(
                new AnalystPageSpecimen(parent, pageSize, individual)
        );

        analystPages.add(
                analystManager.createBiologyPage(
                        parent, pageSize, individual, new BiologyPlugin()
                )
        );

        analystPages.add(
                analystManager.createBehaviorPage(
                        parent, pageSize, individual, new BehaviorPlugin()
                )
        );
    }

    private static class BiologyPlugin implements IBiologyPlugin<IButterfly> {

        @Override
        @OnlyIn(Dist.CLIENT)
        public int addBiologyPages(
                IButterfly butterfly,
                IWidget parent,
                int y,
                IAnalystManager analystManager
        ) {
            IAnalystIcons icons = analystManager.getIcons();

            if (butterfly.getGenome().getNocturnal()) {
                new ControlIconDisplay(
                        parent,
                        (parent.getWidth() - 64) / 2,
                        y,
                        icons.getIconAllDay()
                ).addTooltip(
                        Translator.translateToLocal(
                                AnalystConstants.BIOLOGY_KEY + ".allDay"
                        )
                );
            } else if (butterfly.getGenome().getPrimary().isNocturnal()) {
                new ControlIconDisplay(
                        parent,
                        (parent.getWidth() - 64) / 2,
                        y,
                        icons.getIconNight()
                ).addTooltip(
                        Translator.translateToLocal(
                                AnalystConstants.BIOLOGY_KEY + ".night"
                        )
                );
            } else {
                new ControlIconDisplay(
                        parent,
                        (parent.getWidth() - 64) / 2,
                        y,
                        icons.getIconDaytime()
                ).addTooltip(
                        Translator.translateToLocal(
                                AnalystConstants.BIOLOGY_KEY + ".day"
                        )
                );
            }

            if (!butterfly.getGenome().getTolerantFlyer()) {
                new ControlIconDisplay(
                        parent,
                        (parent.getWidth() - 64) / 2 + 24,
                        y,
                        icons.getIconNoRain()
                ).addTooltip(
                        Translator.translateToLocal(
                                AnalystConstants.BIOLOGY_KEY + ".notRain"
                        )
                );
            } else {
                new ControlIconDisplay(
                        parent,
                        (parent.getWidth() - 64) / 2 + 24,
                        y,
                        icons.getIconRain()
                ).addTooltip(
                        Translator.translateToLocal(
                                AnalystConstants.BIOLOGY_KEY + ".rain"
                        )
                );
            }

            if (butterfly.getGenome().getFireResist()) {
                new ControlIconDisplay(
                        parent,
                        (parent.getWidth() - 64) / 2 + 48,
                        y,
                        icons.getIconNoFire()
                ).addTooltip(
                        Translator.translateToLocal(
                                AnalystConstants.BIOLOGY_KEY + ".nonflammable"
                        )
                );
            } else {
                new ControlIconDisplay(
                        parent,
                        (parent.getWidth() - 64) / 2 + 48,
                        y,
                        icons.getIconFire()
                ).addTooltip(
                        Translator.translateToLocal(
                                AnalystConstants.BIOLOGY_KEY + ".flammable"
                        )
                );
            }

            y += 30;

            int fertility = butterfly.getGenome().getFertility();

            if (fertility > 1) {
                new ControlTextCentered(
                        parent,
                        y,
                        Translator.translateToLocalFormatted(
                                AnalystConstants.BIOLOGY_KEY + ".fertility.moths",
                                fertility
                        )
                ).setColor(parent.getColor());
            } else {
                new ControlTextCentered(
                        parent,
                        y,
                        Translator.translateToLocal(
                                AnalystConstants.BIOLOGY_KEY + ".fertility.moth"
                        )
                ).setColor(parent.getColor());
            }

            y += 32;

            float caterpillarMatureTime = Constants.SPAWN_COEFFICIENT
                    * Math.round(
                            butterfly.getGenome().getLifespan()
                                    / (butterfly.getGenome().getFertility() * 2)
                    );

            new ControlTextCentered(
                    parent,
                    y,
                    Translator.translateToLocal(
                            AnalystConstants.BIOLOGY_KEY + ".caterpillarGestation"
                    )
            ).setColor(parent.getColor());

            y += 12;

            new ControlTextCentered(
                    parent,
                    y,
                    ChatFormatting.BOLD
                            + TimeUtil.getMCDayString(caterpillarMatureTime)
            ).setColor(parent.getColor());

            y += 22;

            int speed = (int) (20.0F * butterfly.getGenome().getSpeed());

            new ControlTextCentered(
                    parent,
                    y,
                    Translator.translateToLocal(
                            AnalystConstants.BIOLOGY_KEY + ".flightSpeed"
                    )
            ).setColor(parent.getColor());

            y += 12;

            new ControlTextCentered(
                    parent,
                    y,
                    ChatFormatting.BOLD
                            + Translator.translateToLocalFormatted(
                                    AnalystConstants.BIOLOGY_KEY + ".blocksPerSec",
                                    speed
                            )
            ).setColor(parent.getColor());

            y += 22;

            return y;
        }
    }

    private static class BehaviorPlugin implements IBehaviourPlugin<IButterfly> {

        @Override
        public int addBehaviourPages(
                IButterfly individual,
                IWidget parent,
                int y
        ) {
            IButterflyGenome genome = individual.getGenome();

            String metabolismAlleleName =
                    Genetics.butterflyBreedingSystem.getAlleleName(
                            EnumButterflyChromosome.METABOLISM,
                            genome.getActiveAllele(
                                    EnumButterflyChromosome.METABOLISM
                            )
                    );

            new ControlTextCentered(
                    parent,
                    y,
                    Translator.translateToLocalFormatted(
                            AnalystConstants.BEHAVIOUR_KEY + ".metabolism",
                            metabolismAlleleName
                    )
            ).setColor(parent.getColor());

            y += 20;

            new ControlTextCentered(
                    parent,
                    y,
                    Translator.translateToLocal(
                            AnalystConstants.BEHAVIOUR_KEY + ".pollinatesNearby"
                    ) + '\n' + genome.getFlowerProvider().getDescription()
            ).setColor(parent.getColor());

            y += 20;

            new ControlTextCentered(
                    parent,
                    y,
                    Translator.translateToLocalFormatted(
                            AnalystConstants.BEHAVIOUR_KEY + ".everyTime",
                            DurationUtil.getTimeString(1500)
                    )
            ).setColor(parent.getColor());

            y += 22;

            IAlleleButterflyEffect effect = genome.getEffect();

            if (!effect.getUID().contains("None")) {
            	String effectKey = "dragonshoard.forestry.allele."
                        + effect.getUID().substring(effect.getUID().lastIndexOf('.') + 1)
                        + ".desc";

            	String effectDescription = Translator.canTranslateToLocal(effectKey)
            	        ? Translator.translateToLocal(effectKey)
            	        : "";

                String localizedEffect = effectDescription.isEmpty()
                        ? Translator.translateToLocalFormatted(
                                AnalystConstants.BEHAVIOUR_KEY + ".effect",
                                effect.getAlleleName()
                        )
                        : effectDescription;

                new ControlText(
                        parent,
                        new Area(4, y, parent.getWidth() - 8, 0),
                        localizedEffect,
                        TextJustification.TOP_CENTER
                ).setColor(parent.getColor());
            }

            return y;
        }
    }

    private static class ClimatePlugin implements IClimatePlugin<IButterfly> {

        @Override
        public EnumTolerance getTemperatureTolerance(IButterfly butterfly) {
            IButterflyGenome genome = butterfly.getGenome();

            IAlleleTolerance tolerance = (IAlleleTolerance)
                    genome.getActiveAllele(
                            EnumButterflyChromosome.TEMPERATURE_TOLERANCE
                    );

            return tolerance.getValue();
        }

        @Override
        public EnumTolerance getHumidityTolerance(IButterfly butterfly) {
            IButterflyGenome genome = butterfly.getGenome();

            IAlleleTolerance tolerance = (IAlleleTolerance)
                    genome.getActiveAllele(
                            EnumButterflyChromosome.HUMIDITY_TOLERANCE
                    );

            return tolerance.getValue();
        }

        @Override
        public boolean showHumiditySection() {
            return true;
        }
    }
}
