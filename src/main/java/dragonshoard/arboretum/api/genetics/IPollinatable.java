package dragonshoard.arboretum.api.genetics;

/**
 * Can be implemented by tile entities, if they wish to be pollinatable.
 */
public interface IPollinatable extends ICheckPollinatable {

	/**
	 * Pollinates this entity.
	 *
	 * @param pollen IIndividual representing the pollen.
	 */
	void mateWith(IIndividual pollen);
}
