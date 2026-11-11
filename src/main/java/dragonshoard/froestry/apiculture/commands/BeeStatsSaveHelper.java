package forestry.apiculture.commands;

import java.util.ArrayList;
import java.util.Collection;

import com.mojang.authlib.GameProfile;

import net.minecraft.world.level.Level;

import forestry.api.apiculture.BeeManager;
import forestry.api.apiculture.IAlleleBeeSpecies;
import forestry.api.apiculture.IApiaristTracker;
import forestry.api.genetics.AlleleManager;
import forestry.api.genetics.IAllele;
import forestry.api.genetics.IAlleleSpecies;
import forestry.api.genetics.IBreedingTracker;
import forestry.core.commands.IStatsSaveHelper;
import forestry.core.utils.StringUtil;
import forestry.core.utils.Translator;

public class BeeStatsSaveHelper implements IStatsSaveHelper {

    @Override
    public String getUnlocalizedSaveStatsString() {
        return "for.chat.command.forestry.bee.save.stats";
    }

    @Override
    public void addExtraInfo(
            Collection<String> statistics,
            IBreedingTracker breedingTracker
    ) {
        IApiaristTracker tracker = (IApiaristTracker) breedingTracker;

        String discoveredLine = Translator.translateToLocal(
                "for.chat.command.forestry.stats.save.key.discovered"
        ) + ":";

        statistics.add(discoveredLine);
        statistics.add(StringUtil.line(discoveredLine.length()));

        String queen = Translator.translateToLocal(
                "for.bees.grammar.queen.type"
        );
        String princess = Translator.translateToLocal(
                "for.bees.grammar.princess.type"
        );
        String drone = Translator.translateToLocal(
                "for.bees.grammar.drone.type"
        );

        statistics.add(queen + ":\t\t" + tracker.getQueenCount());
        statistics.add(princess + ":\t" + tracker.getPrincessCount());
        statistics.add(drone + ":\t\t" + tracker.getDroneCount());
        statistics.add("");
    }

    @Override
    public Collection<IAlleleSpecies> getSpecies() {
        Collection<IAlleleSpecies> species = new ArrayList<>();

        for (IAllele allele :
                AlleleManager.alleleRegistry.getRegisteredAlleles().values()) {
            if (allele instanceof IAlleleBeeSpecies beeSpecies) {
                species.add(beeSpecies);
            }
        }

        return species;
    }

    @Override
    public String getFileSuffix() {
        return "bees";
    }

    @Override
    public IBreedingTracker getBreedingTracker(
            Level level,
            GameProfile gameProfile
    ) {
        return BeeManager.beeRoot.getBreedingTracker(level, gameProfile);
    }
}