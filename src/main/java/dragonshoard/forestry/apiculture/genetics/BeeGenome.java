
package dragonshoard.forestry.apiculture.genetics;

import java.util.concurrent.TimeUnit;

import com.google.common.base.Preconditions;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeChromosome;
import dragonshoard.forestry.api.apiculture.IAlleleBeeEffect;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.genetics.EnumTolerance;
import dragonshoard.forestry.api.genetics.IAlleleFloat;
import dragonshoard.forestry.api.genetics.IAlleleFlowers;
import dragonshoard.forestry.api.genetics.IAlleleInteger;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IChromosome;
import dragonshoard.forestry.api.genetics.IFlowerProvider;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.genetics.Genome;
import dragonshoard.forestry.core.genetics.alleles.AlleleArea;
import dragonshoard.forestry.core.genetics.alleles.AlleleBoolean;
import dragonshoard.forestry.core.genetics.alleles.AlleleTolerance;

public class BeeGenome extends Genome implements IBeeGenome {

    /**
     * 0 - Species (determines product)
     * 1 - Speed
     * 2 - Lifespan
     * 3 - Fertility (Maximum number of offspring)
     * 4 - Preferred temperature
     * 5 - Temperature tolerance (Range +/-)
     * 6 - Nocturnal
     * 7 - Preferred humidity (Arid - Normal - Damp)
     * 8 - Humidity tolerance (Range +/-)
     * 9 - Flight interference tolerance
     * 10 - Cave dwelling
     * 11 - Required flowers
     * 12 - Flower plant chance
     * 13 - Territory
     */

    private static final LoadingCache<CompoundTag, BeeGenome> BEE_GENOME_CACHE =
            CacheBuilder.newBuilder()
                    .maximumSize(128)
                    .expireAfterAccess(1, TimeUnit.MINUTES)
                    .build(new CacheLoader<>() {
                        @Override
                        public BeeGenome load(CompoundTag tag) {
                            return new BeeGenome(tag);
                        }
                    });

    public static BeeGenome fromNBT(CompoundTag tag) {
        return BEE_GENOME_CACHE.getUnchecked(tag);
    }

    /* CONSTRUCTOR */

    private BeeGenome(CompoundTag tag) {
        super(tag);
    }

    public BeeGenome(IChromosome[] chromosomes) {
        super(chromosomes);
    }

    /* NBT RETRIEVAL */

    public static IAlleleBeeSpecies getSpecies(ItemStack itemStack) {
        Preconditions.checkArgument(
                BeeManager.beeRoot.isMember(itemStack),
                "itemStack must be a bee"
        );

        IAlleleSpecies species = getSpeciesDirectly(
                BeeManager.beeRoot,
                itemStack
        );

        if (species instanceof IAlleleBeeSpecies beeSpecies) {
            return beeSpecies;
        }

        return (IAlleleBeeSpecies) getActiveAllele(
                itemStack,
                EnumBeeChromosome.SPECIES,
                BeeManager.beeRoot
        );
    }

    /* INFORMATION RETRIEVAL */

    @Override
    public IAlleleBeeSpecies getPrimary() {
        return (IAlleleBeeSpecies) getActiveAllele(
                EnumBeeChromosome.SPECIES
        );
    }

    @Override
    public IAlleleBeeSpecies getSecondary() {
        return (IAlleleBeeSpecies) getInactiveAllele(
                EnumBeeChromosome.SPECIES
        );
    }

    @Override
    public float getSpeed() {
        return ((IAlleleFloat) getActiveAllele(
                EnumBeeChromosome.SPEED
        )).getValue();
    }

    @Override
    public int getLifespan() {
        return ((IAlleleInteger) getActiveAllele(
                EnumBeeChromosome.LIFESPAN
        )).getValue();
    }

    @Override
    public int getFertility() {
        return ((IAlleleInteger) getActiveAllele(
                EnumBeeChromosome.FERTILITY
        )).getValue();
    }

    @Override
    public EnumTolerance getToleranceTemp() {
        return ((AlleleTolerance) getActiveAllele(
                EnumBeeChromosome.TEMPERATURE_TOLERANCE
        )).getValue();
    }

    @Override
    public boolean getNeverSleeps() {
        return ((AlleleBoolean) getActiveAllele(
                EnumBeeChromosome.NEVER_SLEEPS
        )).getValue();
    }

    @Override
    public EnumTolerance getToleranceHumid() {
        return ((AlleleTolerance) getActiveAllele(
                EnumBeeChromosome.HUMIDITY_TOLERANCE
        )).getValue();
    }

    @Override
    public boolean getToleratesRain() {
        return ((AlleleBoolean) getActiveAllele(
                EnumBeeChromosome.TOLERATES_RAIN
        )).getValue();
    }

    @Override
    public boolean getCaveDwelling() {
        return ((AlleleBoolean) getActiveAllele(
                EnumBeeChromosome.CAVE_DWELLING
        )).getValue();
    }

    @Override
    public IFlowerProvider getFlowerProvider() {
        return ((IAlleleFlowers) getActiveAllele(
                EnumBeeChromosome.FLOWER_PROVIDER
        )).getProvider();
    }

    @Override
    public int getFlowering() {
        return ((IAlleleInteger) getActiveAllele(
                EnumBeeChromosome.FLOWERING
        )).getValue();
    }

    @Override
    public Vec3i getTerritory() {
        return ((AlleleArea) getActiveAllele(
                EnumBeeChromosome.TERRITORY
        )).getArea();
    }

    @Override
    public IAlleleBeeEffect getEffect() {
        return (IAlleleBeeEffect) getActiveAllele(
                EnumBeeChromosome.EFFECT
        );
    }

    @Override
    public ISpeciesRoot getSpeciesRoot() {
        return BeeManager.beeRoot;
    }
}
