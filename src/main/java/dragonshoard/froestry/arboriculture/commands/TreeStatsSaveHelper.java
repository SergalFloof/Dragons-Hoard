
package forestry.arboriculture.commands;

import java.util.ArrayList;
import java.util.Collection;

import net.minecraft.world.level.Level;

import com.mojang.authlib.GameProfile;

import forestry.api.arboriculture.IAlleleTreeSpecies;
import forestry.api.arboriculture.TreeManager;
import forestry.api.genetics.AlleleManager;
import forestry.api.genetics.IAllele;
import forestry.api.genetics.IAlleleSpecies;
import forestry.api.genetics.IBreedingTracker;
import forestry.core.commands.IStatsSaveHelper;

public class TreeStatsSaveHelper implements IStatsSaveHelper {

    @Override
    public String getUnlocalizedSaveStatsString() {
        return "for.chat.command.forestry.tree.save.stats";
    }

    @Override
    public void addExtraInfo(
            Collection<String> statistics,
            IBreedingTracker breedingTracker) {
    }

    @Override
    public Collection<IAlleleSpecies> getSpecies() {
        Collection<IAlleleSpecies> species = new ArrayList<>();

        for (IAllele allele : AlleleManager.alleleRegistry
                .getRegisteredAlleles().values()) {

            if (allele instanceof IAlleleTreeSpecies treeSpecies) {
                species.add(treeSpecies);
            }
        }

        return species;
    }

    @Override
    public String getFileSuffix() {
        return "trees";
    }

    @Override
    public IBreedingTracker getBreedingTracker(
            Level level,
            GameProfile gameProfile) {
        return TreeManager.treeRoot.getBreedingTracker(level, gameProfile);
    }
}
