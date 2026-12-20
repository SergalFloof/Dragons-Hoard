package dragonshoard.arboretum.api.apiculture;

import dragonshoard.arboretum.api.genetics.IAllele;

public interface IBeeMutationFactory {
	/**
	 * Creates a new bee mutation.
	 * Automatically registered with BeeManager.beeRoot.registerMutation()
	 * See IBeeMutationBuilder and IMutationBuilder for adding additional properties to the returned mutation.
	 *
	 * @param parentBee0 A parent bee for this mutation
	 * @param parentBee1 A parent bee for this mutation
	 * @param result     The resulting alleles for this mutation
	 * @param chance     The chance that breeding the two parent bees will result in this mutation
	 * @return a new bee mutation.
	 */
	IBeeMutationBuilder createMutation(IAlleleBeeSpecies parentBee0, IAlleleBeeSpecies parentBee1, IAllele[] result, int chance);
}
