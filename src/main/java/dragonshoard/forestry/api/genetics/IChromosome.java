package dragonshoard.forestry.api.genetics;

import dragonshoard.forestry.api.core.INbtWritable;

/**
 * Implementations other than Forestry's default one are not supported!
 */
public interface IChromosome extends INbtWritable {

	IAllele getPrimaryAllele();

	IAllele getSecondaryAllele();

	IAllele getInactiveAllele();

	IAllele getActiveAllele();

}
