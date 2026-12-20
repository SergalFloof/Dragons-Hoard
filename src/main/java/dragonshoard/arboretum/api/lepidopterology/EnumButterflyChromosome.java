package dragonshoard.arboretum.api.lepidopterology;

import java.util.Locale;

import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleBoolean;
import dragonshoard.arboretum.api.genetics.IAlleleFloat;
import dragonshoard.arboretum.api.genetics.IAlleleFlowers;
import dragonshoard.arboretum.api.genetics.IAlleleInteger;
import dragonshoard.arboretum.api.genetics.IAlleleTolerance;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;

public enum EnumButterflyChromosome implements IChromosomeType {
	/**
	 * Species of the bee. Alleles here must implement {@link IAlleleButterflySpecies}.
	 */
	SPECIES(IAlleleButterflySpecies.class),
	/**
	 * Physical size.
	 */
	SIZE(IAlleleFloat.class),
	/**
	 * Flight speed.
	 */
	SPEED(IAlleleFloat.class),
	/**
	 * How long the butterfly can last without access to matching pollinatables.
	 */
	LIFESPAN(IAlleleInteger.class),
	/**
	 * Species with a higher metabolism have a higher appetite and may cause more damage to their environment.
	 */
	METABOLISM(IAlleleInteger.class),
	/**
	 * Determines likelyhood of caterpillars and length of caterpillar/pupation phase. Also: Number of max caterpillars after mating?
	 */
	FERTILITY(IAlleleInteger.class),
	/**
	 * Not sure yet.
	 */
	TEMPERATURE_TOLERANCE(IAlleleTolerance.class),
	/**
	 * Not sure yet.
	 */
	HUMIDITY_TOLERANCE(IAlleleTolerance.class),
	/**
	 * Only nocturnal butterflys/moths will fly at night. Allows daylight activity for naturally nocturnal species.
	 */
	NOCTURNAL(IAlleleBoolean.class),
	/**
	 * Only tolerant flyers will fly in the rain.
	 */
	TOLERANT_FLYER(IAlleleBoolean.class),
	/**
	 * Fire resistance.
	 */
	FIRE_RESIST(IAlleleBoolean.class),
	/**
	 * Required flowers/leaves.
	 */
	FLOWER_PROVIDER(IAlleleFlowers.class),
	/**
	 * Extra effect to surroundings. (?)
	 */
	EFFECT(IAlleleButterflyEffect.class),

	COCOON(IAlleleButterflyCocoon.class);

	private final Class<? extends IAllele> alleleClass;

	EnumButterflyChromosome(Class<? extends IAllele> alleleClass) {
		this.alleleClass = alleleClass;
	}

	@Override
	public Class<? extends IAllele> getAlleleClass() {
		return alleleClass;
	}

	@Override
	public String getName() {
		return this.toString().toLowerCase(Locale.ENGLISH);
	}

	@Override
	public ISpeciesRoot getSpeciesRoot() {
		return ButterflyManager.butterflyRoot;
	}
}
