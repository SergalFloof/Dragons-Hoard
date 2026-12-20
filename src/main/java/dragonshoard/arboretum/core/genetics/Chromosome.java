
package dragonshoard.arboretum.core.genetics;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IChromosome;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;

public class Chromosome implements IChromosome {

    private static final String UID0_TAG = "UID0";
    private static final String UID1_TAG = "UID1";

    private final IAllele primary;
    private final IAllele secondary;

    public static Chromosome create(
            @Nullable String primarySpeciesUid,
            @Nullable String secondarySpeciesUid,
            IChromosomeType chromosomeType,
            CompoundTag tag) {

        IAllele primary = AlleleManager.alleleRegistry.getAllele(tag.getString(UID0_TAG));
        IAllele secondary = AlleleManager.alleleRegistry.getAllele(tag.getString(UID1_TAG));

        primary = validateAllele(primarySpeciesUid, chromosomeType, primary);
        secondary = validateAllele(secondarySpeciesUid, chromosomeType, secondary);

        return new Chromosome(primary, secondary);
    }

    private static IAllele validateAllele(
            @Nullable String speciesUid,
            IChromosomeType chromosomeType,
            @Nullable IAllele allele) {

        if (!chromosomeType.getAlleleClass().isInstance(allele)) {
            ISpeciesRoot speciesRoot = chromosomeType.getSpeciesRoot();

            IAllele[] template = null;

            if (speciesUid != null) {
                template = speciesRoot.getTemplate(speciesUid);
            }

            if (template == null) {
                template = speciesRoot.getDefaultTemplate();
            }

            return template[chromosomeType.ordinal()];
        }

        return allele;
    }

    public Chromosome(IAllele allele) {
        this(allele, allele);
    }

    public Chromosome(IAllele primary, IAllele secondary) {
        this.primary = primary;
        this.secondary = secondary;
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.putString(UID0_TAG, primary.getUID());
        tag.putString(UID1_TAG, secondary.getUID());
        return tag;
    }

    @Override
    public IAllele getPrimaryAllele() {
        return primary;
    }

    @Override
    public IAllele getSecondaryAllele() {
        return secondary;
    }

    @Override
    public IAllele getActiveAllele() {
        if (primary.isDominant()) {
            return primary;
        }

        if (secondary.isDominant()) {
            return secondary;
        }

        // Both alleles are recessive.
        return primary;
    }

    @Override
    public IAllele getInactiveAllele() {
        if (!secondary.isDominant()) {
            return secondary;
        }

        if (!primary.isDominant()) {
            return primary;
        }

        // Both alleles are dominant.
        return secondary;
    }

    /* HELPER FUNCTIONS */

    public static IChromosome inheritChromosome(
            RandomSource random,
            IChromosome parent1,
            IChromosome parent2
    ) {
        IAllele choice1 = random.nextBoolean()
                ? parent1.getPrimaryAllele()
                : parent1.getSecondaryAllele();

        IAllele choice2 = random.nextBoolean()
                ? parent2.getPrimaryAllele()
                : parent2.getSecondaryAllele();

        return random.nextBoolean()
                ? new Chromosome(choice1, choice2)
                : new Chromosome(choice2, choice1);
    }

    @Override
    public String toString() {
        return "{" + primary + ", " + secondary + "}";
    }
}
