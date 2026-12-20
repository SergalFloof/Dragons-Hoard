package dragonshoard.arboretum.api.lepidopterology;

import javax.annotation.Nullable;

public class ButterflyManager {

	/**
	 * Convenient access to AlleleManager.alleleRegistry.getSpeciesRoot("rootButterflies")
	 *
	 * @implNote Only null if the "lepidopterology" module is not enabled.
	 */
	@Nullable
	public static IButterflyRoot butterflyRoot;

	/**
	 * Used to create new butterflies.
	 *
	 * @implNote Only null if the "lepidopterology" module is not enabled.
	 */
	@Nullable
	public static IButterflyFactory butterflyFactory;

	/**
	 * Used to create new butterfly mutations.
	 *
	 * @implNote Only null if the "lepidopterology" module is not enabled.
	 */
	@Nullable
	public static IButterflyMutationFactory butterflyMutationFactory;
}
