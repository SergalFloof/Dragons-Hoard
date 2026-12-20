package dragonshoard.arboretum.api.genetics;

import java.util.Collection;
import java.util.Collections;

import dragonshoard.arboretum.api.apiculture.IBeekeepingMode;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * Keeps track of who bred, discovered, and researched which species in a world.
 */
public interface IBreedingTracker {

	/**
	 * @return Name of the current {@link IBeekeepingMode}.
	 */
	String getModeName();

	/**
	 * Sets the current {@link IBeekeepingMode}.
	 */
	void setModeName(String name);

	/**
	 * @return Amount of species discovered.
	 */
	int getSpeciesBred();

	/**
	 * Registers the birth of an individual. Will mark it as discovered.
	 */
	void registerBirth(IIndividual individual);

	/**
	 * Registers the pickup of an individual.
	 */
	void registerPickup(IIndividual individual);

	/**
	 * Marks a species as discovered. Should normally only be called from registerIndividual.
	 */
	void registerSpecies(IAlleleSpecies species);

	/**
	 * Registers a successful mutation. Will mark it as discovered.
	 */
	void registerMutation(IMutation mutation);

	/**
	 * Queries the tracker for discovered mutations.
	 *
	 * @param mutation Mutation to query for.
	 * @return {@code true} if the mutation has been discovered.
	 */
	boolean isDiscovered(IMutation mutation);

	/**
	 * Queries the tracker for discovered species.
	 *
	 * @param species Species to check.
	 * @return {@code true} if the species has been bred.
	 */
	boolean isDiscovered(IAlleleSpecies species);

	/**
	 * @return A collection containing the {@link IAllele#getUID()} values of all discovered species.
	 */
	default Collection<String> getDiscoveredSpecies() {
		return Collections.emptyList();
	}

	/**
	 * Registers a successfully researched mutation.
	 * Researched mutations count as discovered and may provide bonuses.
	 */
	void researchMutation(IMutation mutation);

	/**
	 * @return {@code true} if the mutation has been researched.
	 */
	boolean isResearched(IMutation mutation);

	/**
	 * Synchronizes the tracker to the client.
	 */
	void synchToPlayer(Player player);

	/* LOADING & SAVING */

	void decodeFromNBT(CompoundTag tag);

	void encodeToNBT(CompoundTag tag);
}