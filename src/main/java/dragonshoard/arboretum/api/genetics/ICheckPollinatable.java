package dragonshoard.arboretum.api.genetics;

/**
 * Used to check for pollination traits without altering the world by changing
 * vanilla leaves to Forestry ones.
 * For a normal pollinatable that can be mated, see {@link IPollinatable}.
 */
public interface ICheckPollinatable {

	/**
	 * @return Plant type this pollinatable is classified as.
	 * Can be used by bees to determine whether to interact or not.
	 */
	String getPlantType();

	/**
	 * @return The individual containing the genetic information of this pollinatable.
	 */
	IIndividual getPollen();

	/**
	 * Checks whether this can mate with the given pollen.
	 * Must check genetic equivalency.
	 *
	 * @param pollen Individual representing the pollen.
	 * @return {@code true} if mating is possible, {@code false} otherwise.
	 */
	boolean canMateWith(IIndividual pollen);

	/**
	 * @return {@code true} if this has already been pollinated.
	 */
	boolean isPollinated();
}