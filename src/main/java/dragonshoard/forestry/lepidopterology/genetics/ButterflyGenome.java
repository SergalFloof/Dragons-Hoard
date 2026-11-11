
package dragonshoard.forestry.lepidopterology.genetics;

import com.google.common.base.Preconditions;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.genetics.EnumTolerance;
import dragonshoard.forestry.api.genetics.IAlleleFloat;
import dragonshoard.forestry.api.genetics.IAlleleFlowers;
import dragonshoard.forestry.api.genetics.IAlleleInteger;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IChromosome;
import dragonshoard.forestry.api.genetics.IFlowerProvider;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.forestry.api.lepidopterology.IAlleleButterflyCocoon;
import dragonshoard.forestry.api.lepidopterology.IAlleleButterflyEffect;
import dragonshoard.forestry.api.lepidopterology.IAlleleButterflySpecies;
import dragonshoard.forestry.api.lepidopterology.IButterflyGenome;
import dragonshoard.forestry.core.genetics.Genome;
import dragonshoard.forestry.core.genetics.alleles.AlleleBoolean;
import dragonshoard.forestry.core.genetics.alleles.AlleleTolerance;

public class ButterflyGenome extends Genome implements IButterflyGenome {

    // Constructors

    public ButterflyGenome(CompoundTag tag) {
        super(tag);
    }

    public ButterflyGenome(IChromosome[] chromosomes) {
        super(chromosomes);
    }

    // NBT retrieval

    public static IAlleleButterflySpecies getSpecies(ItemStack itemStack) {
        Preconditions.checkArgument(
                ButterflyManager.butterflyRoot.isMember(itemStack),
                "Must be a butterfly"
        );

        IAlleleSpecies species = getSpeciesDirectly(
                ButterflyManager.butterflyRoot,
                itemStack
        );

        if (species instanceof IAlleleButterflySpecies butterflySpecies) {
            return butterflySpecies;
        }

        return (IAlleleButterflySpecies) getActiveAllele(
                itemStack,
                EnumButterflyChromosome.SPECIES,
                ButterflyManager.butterflyRoot
        );
    }

    // Species

    @Override
    public IAlleleButterflySpecies getPrimary() {
        return (IAlleleButterflySpecies) getActiveAllele(
                EnumButterflyChromosome.SPECIES
        );
    }

    @Override
    public IAlleleButterflySpecies getSecondary() {
        return (IAlleleButterflySpecies) getInactiveAllele(
                EnumButterflyChromosome.SPECIES
        );
    }

    @Override
    public float getSize() {
        return ((IAlleleFloat) getActiveAllele(
                EnumButterflyChromosome.SIZE
        )).getValue();
    }

    @Override
    public int getLifespan() {
        return ((IAlleleInteger) getActiveAllele(
                EnumButterflyChromosome.LIFESPAN
        )).getValue();
    }

    @Override
    public float getSpeed() {
        return ((IAlleleFloat) getActiveAllele(
                EnumButterflyChromosome.SPEED
        )).getValue();
    }

    @Override
    public int getMetabolism() {
        return ((IAlleleInteger) getActiveAllele(
                EnumButterflyChromosome.METABOLISM
        )).getValue();
    }

    @Override
    public int getFertility() {
        return ((IAlleleInteger) getActiveAllele(
                EnumButterflyChromosome.FERTILITY
        )).getValue();
    }

    @Override
    public EnumTolerance getToleranceTemp() {
        return ((AlleleTolerance) getActiveAllele(
                EnumButterflyChromosome.TEMPERATURE_TOLERANCE
        )).getValue();
    }

    @Override
    public EnumTolerance getToleranceHumid() {
        return ((AlleleTolerance) getActiveAllele(
                EnumButterflyChromosome.HUMIDITY_TOLERANCE
        )).getValue();
    }

    @Override
    public boolean getNocturnal() {
        return ((AlleleBoolean) getActiveAllele(
                EnumButterflyChromosome.NOCTURNAL
        )).getValue();
    }

    @Override
    public boolean getTolerantFlyer() {
        return ((AlleleBoolean) getActiveAllele(
                EnumButterflyChromosome.TOLERANT_FLYER
        )).getValue();
    }

    @Override
    public boolean getFireResist() {
        return ((AlleleBoolean) getActiveAllele(
                EnumButterflyChromosome.FIRE_RESIST
        )).getValue();
    }

    @Override
    public IFlowerProvider getFlowerProvider() {
        return ((IAlleleFlowers) getActiveAllele(
                EnumButterflyChromosome.FLOWER_PROVIDER
        )).getProvider();
    }

    @Override
    public IAlleleButterflyEffect getEffect() {
        return (IAlleleButterflyEffect) getActiveAllele(
                EnumButterflyChromosome.EFFECT
        );
    }

    @Override
    public IAlleleButterflyCocoon getCocoon() {
        return (IAlleleButterflyCocoon) getActiveAllele(
                EnumButterflyChromosome.COCOON
        );
    }

    @Override
    public ISpeciesRoot getSpeciesRoot() {
        return ButterflyManager.butterflyRoot;
    }
}
