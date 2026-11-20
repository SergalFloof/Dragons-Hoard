
package dragonshoard.binnie.core.genetics;

import com.google.common.base.Preconditions;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.genetics.IGene;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;

import net.minecraft.nbt.CompoundTag;

public class Gene implements IGene {

    private IAllele allele;
    private IChromosomeType chromosome;
    private ISpeciesRoot root;

    public Gene(
            final IAllele allele,
            final IChromosomeType chromosome,
            final ISpeciesRoot root
    ) {
        this.allele = allele;
        this.chromosome = chromosome;
        this.root = root;
    }

    public Gene(final CompoundTag nbt) {
        this.readFromNBT(nbt);
    }

    public static Gene create(final CompoundTag nbt) {
        return new Gene(nbt);
    }

    public static Gene create(
            final IAllele allele,
            final IChromosomeType chromosome,
            final ISpeciesRoot root
    ) {
        return new Gene(allele, chromosome, root);
    }

    @Override
    public ISpeciesRoot getSpeciesRoot() {
        return this.root;
    }

    @Override
    public String toString() {
        return this.getAlleleName();
    }

    @Override
    public void readFromNBT(final CompoundTag nbt) {
        this.allele = AlleleManager.alleleRegistry.getAllele(
                nbt.getString("allele")
        );

        String rootKey = nbt.getString("root");
        ISpeciesRoot root = AlleleManager.alleleRegistry.getSpeciesRoot(rootKey);

        Preconditions.checkArgument(
                root != null,
                "Could not find root: %s",
                rootKey
        );

        this.root = root;

        final int chromoID = nbt.getByte("chromo");

        Preconditions.checkArgument(
                chromoID >= 0 && chromoID < this.root.getKaryotype().length,
                "Invalid chromosomeId: %s",
                chromoID
        );

        this.chromosome = this.root.getKaryotype()[chromoID];
    }

    @Override
    public CompoundTag writeToNBT(final CompoundTag nbt) {
        nbt.putString("allele", this.allele.getUID());
        nbt.putString("root", this.root.getUID());
        nbt.putByte("chromo", (byte) this.chromosome.ordinal());

        return nbt;
    }

    @Override
    public CompoundTag getNBTTagCompound() {
        final CompoundTag nbt = new CompoundTag();
        this.writeToNBT(nbt);
        return nbt;
    }

    @Override
    public String getName() {
        return Binnie.GENETICS
                .getSystem(this.root)
                .getAlleleName(this.chromosome, this.allele);
    }

    public IBreedingSystem getSystem() {
        return Binnie.GENETICS.getSystem(this.root);
    }

    @Override
    public IChromosomeType getChromosome() {
        return this.chromosome;
    }

    @Override
    public IAllele getAllele() {
        return this.allele;
    }

    @Override
    public boolean equals(final Object obj) {
        if (!(obj instanceof Gene)) {
            return false;
        }

        final Gene gene = (Gene) obj;

        return this.allele == gene.allele
                && this.chromosome.ordinal() == gene.chromosome.ordinal()
                && this.root == gene.root;
    }

    public String getAlleleName() {
        return this.getSystem().getAlleleName(this.chromosome, this.allele);
    }

    public String getShortChromosomeName() {
        return this.getSystem().getChromosomeShortName(this.chromosome);
    }
}
