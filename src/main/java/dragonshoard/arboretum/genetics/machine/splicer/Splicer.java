
package dragonshoard.arboretum.genetics.machine.splicer;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.core.genetics.IGene;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IChromosome;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class Splicer {

    public static final int SLOT_SERUM_VIAL = 0;
    public static final int[] SLOT_SERUM_RESERVE = {1, 2};
    public static final int[] SLOT_SERUM_EXPENDED = {3, 4};
    public static final int[] SLOT_RESERVE = {5, 6, 7, 8, 9};
    public static final int SLOT_TARGET = 9;
    public static final int[] SLOT_FINISHED = {10, 11, 12, 13};

    public static void setGene(
            final IGene gene,
            final ItemStack target,
            final boolean setPrimary,
            final boolean setSecondary
    ) {
        final IChromosomeType chromosomeType = gene.getChromosome();
        final int chromosomeID = chromosomeType.ordinal();

        final Class<? extends IAllele> alleleClass =
                chromosomeType.getAlleleClass();

        if (!alleleClass.isInstance(gene.getAllele())) {
            return;
        }

        final CompoundTag targetTag = target.getTag();
        CompoundTag mate = null;

        if (targetTag != null && targetTag.contains("Mate")) {
            mate = targetTag.getCompound("Mate").copy();
        }

        final ISpeciesRoot speciesRoot =
                AlleleManager.alleleRegistry.getSpeciesRoot(target);

        Preconditions.checkNotNull(speciesRoot);

        final IIndividual original = speciesRoot.getMember(target);

        Preconditions.checkNotNull(original);

        final IChromosome[] chromosomes =
                original.getGenome().getChromosomes();

        final IAllele[] primaryAlleles =
                new IAllele[chromosomes.length];

        final IAllele[] secondaryAlleles =
                new IAllele[chromosomes.length];

        for (int i = 0; i < chromosomes.length; i++) {
            final IChromosome chromosome = chromosomes[i];

            if (i == chromosomeID && setPrimary) {
                primaryAlleles[i] = gene.getAllele();
            } else {
                primaryAlleles[i] = chromosome.getPrimaryAllele();
            }

            if (i == chromosomeID && setSecondary) {
                secondaryAlleles[i] = gene.getAllele();
            } else {
                secondaryAlleles[i] = chromosome.getSecondaryAllele();
            }
        }

        final IIndividual individual =
                speciesRoot.templateAsIndividual(
                        primaryAlleles,
                        secondaryAlleles
                );

        if (original.isAnalyzed()) {
            individual.analyze();
        }

        if (original instanceof IBee individualBee
                && individual instanceof IBee originalBee) {
            individualBee.setIsNatural(originalBee.isNatural());
        }

        final CompoundTag nbt = new CompoundTag();
        individual.writeToNBT(nbt);

        if (mate != null) {
            nbt.put("Mate", mate);
        }

        target.setTag(nbt);
    }
}
