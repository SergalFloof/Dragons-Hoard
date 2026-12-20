package dragonshoard.arboretum.api.genetics;

import javax.annotation.Nullable;

import net.minecraft.world.level.Level;



public interface IIndividualLiving extends IIndividual {

	/**
	 * @return Genetic information of the mate, null if unmated.
	 */
	@Nullable
	IGenome getMate();

	/**
	 * @return Current health of the individual.
	 */
	int getHealth();

	/**
	 * Set the current health of the individual.
	 */
	void setHealth(int health);

	/**
	 * @return Maximum health of the individual.
	 */
	int getMaxHealth();

	/**
	 * Age the individual.
	 */
	void age(Level world, float ageModifier);

	/**
	 * Mate with the given individual.
	 *
	 * @param individual the {@link IIndividual} to mate this one with.
	 */
	void mate(IIndividual individual);

	/**
	 * @return true if the individual is among the living.
	 */
	boolean isAlive();

}
