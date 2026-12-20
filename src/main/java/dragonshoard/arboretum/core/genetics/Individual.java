
package dragonshoard.arboretum.core.genetics;

import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IIndividual;
import net.minecraft.nbt.CompoundTag;

public abstract class Individual implements IIndividual {

    protected boolean isAnalyzed;

    protected Individual() {
        isAnalyzed = false;
    }

    protected Individual(CompoundTag nbt) {
        isAnalyzed = nbt.getBoolean("IsAnalyzed");
    }

    @Override
    public boolean isAnalyzed() {
        return isAnalyzed;
    }

    @Override
    public boolean analyze() {
        if (isAnalyzed) {
            return false;
        }

        isAnalyzed = true;
        return true;
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        nbt.putBoolean("IsAnalyzed", isAnalyzed);
        return nbt;
    }

    /* IDENTIFICATION */

    @Override
    public String getIdent() {
        return getGenome().getPrimary().getUID();
    }

    @Override
    public String getDisplayName() {
        return getGenome().getPrimary().getAlleleName();
    }

    /* INFORMATION */

    @Override
    public boolean hasEffect() {
        return getGenome().getPrimary().hasEffect();
    }

    @Override
    public boolean isSecret() {
        return getGenome().getPrimary().isSecret();
    }

    @Override
    public boolean isGeneticEqual(IIndividual other) {
        return getGenome().isGeneticEqual(other.getGenome());
    }

    @Override
    public boolean isPureBred(IChromosomeType chromosomeType) {
        return getGenome().getActiveAllele(chromosomeType).getUID()
                .equals(getGenome().getInactiveAllele(chromosomeType).getUID());
    }
}
