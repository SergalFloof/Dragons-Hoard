
package dragonshoard.arboretum.genetics.machine.acclimatiser;

import net.minecraft.world.item.ItemStack;

import java.util.Random;

import dragonshoard.arboretum.api.core.genetics.IGene;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAlleleTolerance;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.genetics.acclimatiser.IToleranceType;
import dragonshoard.arboretum.core.genetics.Gene;
import dragonshoard.arboretum.core.genetics.Tolerance;
import dragonshoard.arboretum.genetics.machine.splicer.Splicer;

class ToleranceSystem {

    private final String speciesRootUid;
    private final IChromosomeType chromosomeType;
    private final IToleranceType type;

    ToleranceSystem(
            final IChromosomeType chromosomeType,
            final IToleranceType type
    ) {
        this.speciesRootUid = chromosomeType.getSpeciesRoot().getUID();
        this.chromosomeType = chromosomeType;
        this.type = type;
    }

    public boolean canAlter(final ItemStack stack, final ItemStack acclim) {
        final IIndividual member =
                AlleleManager.alleleRegistry.getIndividual(stack);

        if (member == null) {
            return false;
        }

        final IGenome genome = member.getGenome();
        final IAlleleTolerance toleranceAllele =
                (IAlleleTolerance) genome.getActiveAllele(this.chromosomeType);

        final Tolerance tolerance = Tolerance.get(toleranceAllele.getValue());
        final float effect = this.type.getEffect(acclim);

        return (effect > 0.0f && tolerance.getBounds()[1] < 5)
                || (effect < 0.0f && tolerance.getBounds()[0] > -5);
    }

    public ItemStack alter(final ItemStack stack, final ItemStack acclim) {
        final Random random = new Random();
        final float effect = this.type.getEffect(acclim);

        if (random.nextFloat() > Math.abs(effect)) {
            return stack;
        }

        final IIndividual member =
                AlleleManager.alleleRegistry.getIndividual(stack);

        if (member == null) {
            return stack;
        }

        final IGenome genome = member.getGenome();
        final IAlleleTolerance toleranceAllele =
                (IAlleleTolerance) genome.getActiveAllele(this.chromosomeType);

        final Tolerance tolerance = Tolerance.get(toleranceAllele.getValue());
        final Tolerance newTolerance =
                Acclimatiser.alterTolerance(tolerance, effect);

        if (random.nextFloat()
                > 1.0f / (-newTolerance.getBounds()[0]
                + newTolerance.getBounds()[1])) {
            return stack;
        }

        final ISpeciesRoot root = genome.getSpeciesRoot();

        final boolean setPrimary = random.nextBoolean();
        final boolean setSecondary = !setPrimary;

        final IGene gene = new Gene(
                newTolerance.getAllele(),
                this.chromosomeType,
                root
        );

        Splicer.setGene(gene, stack, setPrimary, setSecondary);

        return stack;
    }

    public String getSpeciesRootUid() {
        return this.speciesRootUid;
    }

    public IToleranceType getType() {
        return this.type;
    }
}
