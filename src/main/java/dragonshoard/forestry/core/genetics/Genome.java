
package dragonshoard.forestry.core.genetics;

import java.util.Arrays;

import javax.annotation.Nullable;

import com.google.common.base.MoreObjects;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IChromosome;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.IGenome;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.utils.Log;

public abstract class Genome implements IGenome {

    private static final String SLOT_TAG = "Slot";
    private static final String GENOME_TAG = "Genome";
    private static final String CHROMOSOMES_TAG = "Chromosomes";

    private final IChromosome[] chromosomes;

    protected Genome(CompoundTag tag) {
        this.chromosomes = getChromosomes(tag, getSpeciesRoot());
    }

    protected Genome(IChromosome[] chromosomes) {
        checkChromosomes(chromosomes);
        this.chromosomes = Arrays.copyOf(chromosomes, chromosomes.length);
    }

    private void checkChromosomes(IChromosome[] chromosomes) {
        if (chromosomes.length != getDefaultTemplate().length) {
            String message = String.format(
                    "Tried to create a genome for '%s' from an invalid chromosome template.\n%s",
                    getSpeciesRoot().getUID(),
                    chromosomesToString(chromosomes)
            );
            throw new IllegalArgumentException(message);
        }

        IChromosomeType[] karyotype = getSpeciesRoot().getKaryotype();

        for (int i = 0; i < karyotype.length; i++) {
            IChromosomeType chromosomeType = karyotype[i];
            IChromosome chromosome = chromosomes[i];

            if (chromosome == null) {
                throw new IllegalArgumentException(String.format(
                        "Tried to create a genome for '%s' from an invalid chromosome template. "
                                + "Missing chromosome '%s'.\n%s",
                        getSpeciesRoot().getUID(),
                        chromosomeType.getName(),
                        chromosomesToString(chromosomes)
                ));
            }

            IAllele primary = chromosome.getPrimaryAllele();
            if (primary == null) {
                throw new IllegalArgumentException(String.format(
                        "Tried to create a genome for '%s' from an invalid chromosome template. "
                                + "Missing primary allele for '%s'.\n%s",
                        getSpeciesRoot().getUID(),
                        chromosomeType.getName(),
                        chromosomesToString(chromosomes)
                ));
            }

            IAllele secondary = chromosome.getSecondaryAllele();
            if (secondary == null) {
                throw new IllegalArgumentException(String.format(
                        "Tried to create a genome for '%s' from an invalid chromosome template. "
                                + "Missing secondary allele for '%s'.\n%s",
                        getSpeciesRoot().getUID(),
                        chromosomeType.getName(),
                        chromosomesToString(chromosomes)
                ));
            }

            Class<? extends IAllele> alleleClass = chromosomeType.getAlleleClass();

            if (!alleleClass.isInstance(primary)) {
                throw new IllegalArgumentException(String.format(
                        "Tried to create a genome for '%s' from an invalid chromosome template. "
                                + "Incorrect type for primary allele '%s'.\n%s",
                        getSpeciesRoot().getUID(),
                        chromosomeType.getName(),
                        chromosomesToString(chromosomes)
                ));
            }

            if (!alleleClass.isInstance(secondary)) {
                throw new IllegalArgumentException(String.format(
                        "Tried to create a genome for '%s' from an invalid chromosome template. "
                                + "Incorrect type for secondary allele '%s'.\n%s",
                        getSpeciesRoot().getUID(),
                        chromosomeType.getName(),
                        chromosomesToString(chromosomes)
                ));
            }
        }
    }

    private String chromosomesToString(IChromosome[] chromosomes) {
        StringBuilder builder = new StringBuilder();
        IChromosomeType[] karyotype = getSpeciesRoot().getKaryotype();

        for (int i = 0; i < chromosomes.length; i++) {
            String chromosomeName = i < karyotype.length
                    ? karyotype[i].getName()
                    : "Unknown chromosome " + i;

            builder.append(chromosomeName)
                    .append(": ")
                    .append(chromosomes[i])
                    .append('\n');
        }

        return builder.toString();
    }

    private IAllele[] getDefaultTemplate() {
        return getSpeciesRoot().getDefaultTemplate();
    }

    // NBT RETRIEVAL

    /**
     * Quickly gets the species without loading the whole genome.
     * This is used by the client for rendering.
     */
    @Nullable
    public static IAlleleSpecies getSpeciesDirectly(
            ISpeciesRoot speciesRoot,
            ItemStack itemStack) {

        IAllele allele = getSpeciesDirectly(
                itemStack,
                speciesRoot.getSpeciesChromosomeType(),
                true
        );

        return allele instanceof IAlleleSpecies species ? species : null;
    }

    /**
     * Quickly gets an allele without loading the whole genome.
     */
    @Nullable
    public static IAllele getSpeciesDirectly(
            ItemStack itemStack,
            IChromosomeType chromosomeType,
            boolean active) {

        CompoundTag itemTag = itemStack.getTag();

        if (itemTag == null || !itemTag.contains(GENOME_TAG, Tag.TAG_COMPOUND)) {
            return null;
        }

        CompoundTag genomeTag = itemTag.getCompound(GENOME_TAG);
        ListTag chromosomeList = genomeTag.getList(CHROMOSOMES_TAG, Tag.TAG_COMPOUND);

        int slot = chromosomeType.ordinal();
        CompoundTag chromosomeTag = findChromosomeTag(chromosomeList, slot);

        if (chromosomeTag == null) {
            return null;
        }

        Chromosome chromosome = Chromosome.create(
                null,
                null,
                chromosomeType,
                chromosomeTag
        );

        return active
                ? chromosome.getActiveAllele()
                : chromosome.getInactiveAllele();
    }

    private static IChromosome getChromosome(
            ItemStack itemStack,
            IChromosomeType chromosomeType,
            ISpeciesRoot speciesRoot) {

        CompoundTag itemTag = itemStack.getOrCreateTag();
        CompoundTag genomeTag = itemTag.getCompound(GENOME_TAG);

        if (!itemTag.contains(GENOME_TAG, Tag.TAG_COMPOUND)
                || genomeTag.isEmpty()) {

            Log.error("Got a genetic item with no genome, setting it to a default value.");

            IAllele[] defaultTemplate = speciesRoot.getDefaultTemplate();
            IGenome genome = speciesRoot.templateAsGenome(defaultTemplate);

            genomeTag = genome.writeToNBT(new CompoundTag());
            itemTag.put(GENOME_TAG, genomeTag);
        }

        IChromosome[] chromosomes = getChromosomes(genomeTag, speciesRoot);
        int ordinal = chromosomeType.ordinal();

        if (ordinal < 0 || ordinal >= chromosomes.length || chromosomes[ordinal] == null) {
            throw new IllegalStateException(
                    "Missing chromosome '" + chromosomeType.getName()
                            + "' in genome for '" + speciesRoot.getUID() + "'."
            );
        }

        return chromosomes[ordinal];
    }

    private static IChromosome[] getChromosomes(
            CompoundTag genomeTag,
            ISpeciesRoot speciesRoot) {

        ListTag chromosomeList = genomeTag.getList(CHROMOSOMES_TAG, Tag.TAG_COMPOUND);
        IChromosomeType[] karyotype = speciesRoot.getKaryotype();

        IChromosome[] chromosomes = new IChromosome[
                speciesRoot.getDefaultTemplate().length
        ];

        String primarySpeciesUid = null;
        String secondarySpeciesUid = null;

        for (int i = 0; i < chromosomeList.size(); i++) {
            CompoundTag chromosomeTag = chromosomeList.getCompound(i);
            int ordinal = chromosomeTag.getByte(SLOT_TAG) & 0xFF;

            if (ordinal >= 0 && ordinal < chromosomes.length && ordinal < karyotype.length) {
                IChromosomeType chromosomeType = karyotype[ordinal];

                Chromosome chromosome = Chromosome.create(
                        primarySpeciesUid,
                        secondarySpeciesUid,
                        chromosomeType,
                        chromosomeTag
                );

                chromosomes[ordinal] = chromosome;

                if (ordinal == speciesRoot.getSpeciesChromosomeType().ordinal()) {
                    primarySpeciesUid = chromosome.getPrimaryAllele().getUID();
                    secondarySpeciesUid = chromosome.getSecondaryAllele().getUID();
                }
            }
        }

        return chromosomes;
    }

    @Nullable
    private static CompoundTag findChromosomeTag(ListTag chromosomeList, int slot) {
        for (int i = 0; i < chromosomeList.size(); i++) {
            CompoundTag chromosomeTag = chromosomeList.getCompound(i);

            if ((chromosomeTag.getByte(SLOT_TAG) & 0xFF) == slot) {
                return chromosomeTag;
            }
        }

        return null;
    }

    public static IAllele getAllele(
            ItemStack itemStack,
            IChromosomeType type,
            boolean active) {

        IAllele allele = getSpeciesDirectly(itemStack, type, active);

        if (allele == null) {
            IChromosome chromosome = getChromosome(
                    itemStack,
                    type,
                    type.getSpeciesRoot()
            );

            allele = active
                    ? chromosome.getActiveAllele()
                    : chromosome.getInactiveAllele();
        }

        return allele;
    }

    @Nullable
    public static <A extends IAllele> A getAllele(
            ItemStack itemStack,
            IChromosomeType type,
            boolean active,
            Class<? extends A> alleleClass) {

        IAllele allele = getAllele(itemStack, type, active);

        return alleleClass.isInstance(allele)
                ? alleleClass.cast(allele)
                : null;
    }

    protected static IAllele getActiveAllele(
            ItemStack itemStack,
            IChromosomeType chromosomeType,
            ISpeciesRoot speciesRoot) {

        IChromosome chromosome = getChromosome(
                itemStack,
                chromosomeType,
                speciesRoot
        );

        return chromosome.getActiveAllele();
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        ListTag chromosomeList = new ListTag();

        for (int i = 0; i < chromosomes.length; i++) {
            if (chromosomes[i] != null) {
                CompoundTag chromosomeTag = new CompoundTag();

                chromosomeTag.putByte(SLOT_TAG, (byte) i);
                chromosomes[i].writeToNBT(chromosomeTag);

                chromosomeList.add(chromosomeTag);
            }
        }

        tag.put(CHROMOSOMES_TAG, chromosomeList);
        return tag;
    }

    // INFORMATION RETRIEVAL

    @Override
    public IChromosome[] getChromosomes() {
        return Arrays.copyOf(chromosomes, chromosomes.length);
    }

    @Override
    public IAllele getActiveAllele(IChromosomeType chromosomeType) {
        return chromosomes[chromosomeType.ordinal()].getActiveAllele();
    }

    @Override
    public IAllele getInactiveAllele(IChromosomeType chromosomeType) {
        return chromosomes[chromosomeType.ordinal()].getInactiveAllele();
    }

    @Override
    public boolean isGeneticEqual(IGenome other) {
        IChromosome[] otherChromosomes = other.getChromosomes();

        if (chromosomes.length != otherChromosomes.length) {
            return false;
        }

        for (int i = 0; i < chromosomes.length; i++) {
            IChromosome chromosome = chromosomes[i];
            IChromosome otherChromosome = otherChromosomes[i];

            if (chromosome == null && otherChromosome == null) {
                continue;
            }

            if (chromosome == null || otherChromosome == null) {
                return false;
            }

            if (!chromosome.getPrimaryAllele().getUID()
                    .equals(otherChromosome.getPrimaryAllele().getUID())) {
                return false;
            }

            if (!chromosome.getSecondaryAllele().getUID()
                    .equals(otherChromosome.getSecondaryAllele().getUID())) {
                return false;
            }
        }

        return true;
    }

    @Override
    public String toString() {
        MoreObjects.ToStringHelper helper = MoreObjects.toStringHelper(this);

        int i = 0;
        for (IChromosome chromosome : chromosomes) {
            helper.add(String.valueOf(i++), chromosome);
        }

        return helper.toString();
    }
}
