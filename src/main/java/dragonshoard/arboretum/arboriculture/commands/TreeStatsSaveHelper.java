
package dragonshoard.arboretum.arboriculture.commands;

import java.util.ArrayList;
import java.util.Collection;

import net.minecraft.world.level.Level;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.core.commands.IStatsSaveHelper;

public class TreeStatsSaveHelper implements IStatsSaveHelper {

    @Override
    public String getUnlocalizedSaveStatsString() {
        return "for.chat.command.dragonshoard.arboretum.tree.save.stats";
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
