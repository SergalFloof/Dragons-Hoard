
package dragonshoard.arboretum.api.botany.genetics;

import java.util.Locale;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleArea;
import dragonshoard.arboretum.api.genetics.IAlleleFloat;
import dragonshoard.arboretum.api.genetics.IAlleleInteger;
import dragonshoard.arboretum.api.genetics.IAlleleTolerance;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;

public enum EnumFlowerChromosome implements IChromosomeType {
    SPECIES(IAlleleFlowerSpecies.class),
    PRIMARY(IAlleleInteger.class),
    SECONDARY(IAlleleInteger.class),
    FERTILITY(IAlleleInteger.class),
    TERRITORY(IAlleleArea.class),
    EFFECT(IAlleleFlowerEffect.class),
    LIFESPAN(IAlleleInteger.class),
    TEMPERATURE_TOLERANCE(IAlleleTolerance.class),
    HUMIDITY_TOLERANCE(IAlleleTolerance.class),
    PH_TOLERANCE(IAlleleTolerance.class),
    SAPPINESS(IAlleleFloat.class),
    STEM(IAlleleInteger.class);

    private final Class<? extends IAllele> cls;

    EnumFlowerChromosome(Class<? extends IAllele> cls) {
        this.cls = cls;
    }

    @Override
    public Class<? extends IAllele> getAlleleClass() {
        return cls;
    }

    @Override
    public String getName() {
        return toString().toLowerCase(Locale.ENGLISH);
    }

    @Override
    public ISpeciesRoot getSpeciesRoot() {
        return AlleleManager.alleleRegistry.getSpeciesRoot("rootFlowers");
    }
}
