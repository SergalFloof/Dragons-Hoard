
package dragonshoard.forestry.genetics.config;

import dragonshoard.forestry.core.config.ConfigFile;
import dragonshoard.forestry.core.utils.Translator;

import net.minecraftforge.common.ForgeConfigSpec;

@ConfigFile(filename = "/config/forestry/genetics/main.conf")
public class ConfigurationMain implements IConfigurable {

    private static final String MACHINES = "Machines";

    public static ForgeConfigSpec.IntValue acclimatiserEnergy;

    public static ForgeConfigSpec.IntValue analyserEnergy;
    public static ForgeConfigSpec.IntValue analyserTime;

    public static ForgeConfigSpec.IntValue genepoolEnergy;
    public static ForgeConfigSpec.IntValue genepoolTime;

    public static ForgeConfigSpec.IntValue incubatorEnergy;

    public static ForgeConfigSpec.IntValue inoculatorEnergy;
    public static ForgeConfigSpec.IntValue inoculatorTime;

    public static ForgeConfigSpec.IntValue isolatorEnergy;
    public static ForgeConfigSpec.IntValue isolatorTime;

    public static ForgeConfigSpec.IntValue polymeriserEnergy;
    public static ForgeConfigSpec.IntValue polymeriserTime;

    public static ForgeConfigSpec.IntValue sequencerTimeMultiplier;
    public static ForgeConfigSpec.IntValue sequencerEnergyMultiplier;

    public static ForgeConfigSpec.IntValue splicerEnergy;
    public static ForgeConfigSpec.IntValue splicerTime;

    @Override
    public void configure(ForgeConfigSpec.Builder builder) {

        builder.comment("Energy and time settings for machines")
                .push(MACHINES);

        acclimatiserEnergy = builder
                .comment(Translator.translateToLocal("genetics.config.acclimatiser.energy"))
                .defineInRange("acclimatiserEnergy", 2, 0, 10);

        analyserEnergy = builder
                .comment(Translator.translateToLocal("genetics.config.analyser.energy"))
                .defineInRange("analyserEnergy", 9000, 0, 50000);

        analyserTime = builder
                .comment(Translator.translateToLocal("genetics.config.analyser.time"))
                .defineInRange("analyserTime", 300, 0, 1500);

        genepoolEnergy = builder
                .comment(Translator.translateToLocal("genetics.config.genepool.energy"))
                .defineInRange("genepoolEnergy", 8000, 0, 50000);

        genepoolTime = builder
                .comment(Translator.translateToLocal("genetics.config.genepool.time"))
                .defineInRange("genepoolTime", 400, 0, 1500);

        incubatorEnergy = builder
                .comment(Translator.translateToLocal("genetics.config.incubator.energy"))
                .defineInRange("incubatorEnergy", 2, 0, 10);

        inoculatorEnergy = builder
                .comment(Translator.translateToLocal("genetics.config.inoculator.energy"))
                .defineInRange("inoculatorEnergy", 60000, 0, 100000);

        inoculatorTime = builder
                .comment(Translator.translateToLocal("genetics.config.inoculator.time"))
                .defineInRange("inoculatorTime", 12000, 0, 20000);

        isolatorEnergy = builder
                .comment(Translator.translateToLocal("genetics.config.isolator.energy"))
                .defineInRange("isolatorEnergy", 192000, 0, 400000);

        isolatorTime = builder
                .comment(Translator.translateToLocal("genetics.config.isolator.time"))
                .defineInRange("isolatorTime", 4800, 0, 10000);

        polymeriserEnergy = builder
                .comment(Translator.translateToLocal("genetics.config.polymeriser.energy"))
                .defineInRange("polymeriserEnergy", 96000, 0, 200000);

        polymeriserTime = builder
                .comment(Translator.translateToLocal("genetics.config.polymeriser.time"))
                .defineInRange("polymeriserTime", 2400, 0, 5000);

        sequencerEnergyMultiplier = builder
                .comment(Translator.translateToLocal("genetics.config.sequencer.energy"))
                .defineInRange("sequencerEnergyMultiplier", 20, 0, 40);

        sequencerTimeMultiplier = builder
                .comment(Translator.translateToLocal("genetics.config.sequencer.time"))
                .defineInRange("sequencerTimeMultiplier", 19200, 0, 40000);

        splicerEnergy = builder
                .comment(Translator.translateToLocal("genetics.config.splicer.energy"))
                .defineInRange("splicerEnergy", 12000000, 0, 30000000);

        splicerTime = builder
                .comment(Translator.translateToLocal("genetics.config.splicer.time"))
                .defineInRange("splicerTime", 1200, 0, 5000);

        builder.pop();
    }
}
