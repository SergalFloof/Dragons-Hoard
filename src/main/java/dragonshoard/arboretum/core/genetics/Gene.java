
package dragonshoard.arboretum.core.genetics;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.api.core.genetics.IGene;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import net.minecraft.nbt.CompoundTag;

public class Gene implements IGene {

    private IAllele allele;
    private IChromosomeType chromosome;
    private ISpeciesRoot root;

    public Gene(
            IAllele allele,
            IChromosomeType chromosome,
            ISpeciesRoot root
    ) {
        this.allele = allele;
        this.chromosome = chromosome;
        this.root = root;
    }

    public Gene(CompoundTag nbt) {
        readFromNBT(nbt);
    }

    public static Gene create(CompoundTag nbt) {
        return new Gene(nbt);
    }

    public static Gene create(
            IAllele allele,
            IChromosomeType chromosome,
            ISpeciesRoot root
    ) {
        return new Gene(allele, chromosome, root);
    }

    @Override
    public ISpeciesRoot getSpeciesRoot() {
        return root;
    }

    @Override
    public String toString() {
        return getAlleleName();
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
        allele = AlleleManager.alleleRegistry.getAllele(
                nbt.getString("allele")
        );

        String rootKey = nbt.getString("root");
        ISpeciesRoot speciesRoot =
                AlleleManager.alleleRegistry.getSpeciesRoot(rootKey);

        Preconditions.checkArgument(
                speciesRoot != null,
                "Could not find root: %s",
                rootKey
        );

        root = speciesRoot;

        int chromoID = nbt.getByte("chromo");

        Preconditions.checkArgument(
                chromoID >= 0 && chromoID < root.getKaryotype().length,
                "Invalid chromosomeId: %s",
                chromoID
        );

        chromosome = root.getKaryotype()[chromoID];
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        nbt.putString("allele", allele.getUID());
        nbt.putString("root", root.getUID());
        nbt.putByte("chromo", (byte) chromosome.ordinal());

        return nbt;
    }

    @Override
    public CompoundTag getNBTTagCompound() {
        CompoundTag nbt = new CompoundTag();
        writeToNBT(nbt);
        return nbt;
    }

    @Override
    public String getName() {
        return ForestryManagerBase.getManager(ManagerGenetics.class)
                .getSystem(root)
                .getAlleleName(chromosome, allele);
    }

    public IBreedingSystem getSystem() {
        return ForestryManagerBase.getManager(ManagerGenetics.class).getSystem(root);
    }

    @Override
    public IChromosomeType getChromosome() {
        return chromosome;
    }

    @Override
    public IAllele getAllele() {
        return allele;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Gene gene)) {
            return false;
        }

        return allele == gene.allele
                && chromosome.ordinal() == gene.chromosome.ordinal()
                && root == gene.root;
    }

    @Override
    public int hashCode() {
        int result = System.identityHashCode(allele);
        result = 31 * result + chromosome.ordinal();
        result = 31 * result + System.identityHashCode(root);
        return result;
    }

    public String getAlleleName() {
        return getSystem().getAlleleName(chromosome, allele);
    }

    public String getShortChromosomeName() {
        return getSystem().getChromosomeShortName(chromosome);
    }
}
