package dragonshoard.arboretum.api.lepidopterology;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.IErrorState;
import dragonshoard.arboretum.api.genetics.IIndividualLiving;

import java.util.Set;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface IButterfly extends IIndividualLiving {

	@Override
	IButterflyGenome getGenome();

	/**
	 * @return Genetic information of the mate, null if unmated.
	 */
	@Override
	IButterflyGenome getMate();

	/**
	 * @return Physical size of the butterfly.
	 */
	float getSize();

	/**
	 * @return true if the butterfly can naturally spawn at the given location at this time. (Used to auto-spawn butterflies from tree leaves.)
	 */
	boolean canSpawn(Level world, double x, double y, double z);

	/**
	 * @return true if the butterfly can take flight at the given location at this time. (Used to auto-spawn butterflies from dropped items.)
	 */
	boolean canTakeFlight(Level world, double x, double y, double z);

	/**
	 * @return true if the environment (temperature, humidity) is valid for the butterfly at the given location.
	 */
	boolean isAcceptedEnvironment(Level world, double x, double y, double z);

	/**
	 * @return create a caterpillar with the two genome's from the nursery.
	 */
	@Nullable
	IButterfly spawnCaterpillar(Level world, IButterflyNursery nursery);

	/**
	 * Determines whether the caterpillar can grow.
	 *
	 * @param cocoon  the {@link IButterflyCocoon} the caterpillar resides in.
	 * @param nursery the {@link IButterflyNursery} of the caterpillar.
	 * @return an empty set if the caterpillar can grow, a set of error states if the caterpillar can not grow
	 * @since 5.3.3
	 */
	Set<IErrorState> getCanGrow(IButterflyNursery nursery, @Nullable IButterflyCocoon cocoon);

	/**
	 * Determines whether the caterpillar can spawn. (Used to auto-spawn butterflies out of a cocoon.)
	 *
	 * @param cocoon  the {@link IButterflyCocoon} the caterpillar resides in.
	 * @param nursery the {@link IButterflyNursery} of the caterpillar.
	 * @return an empty set if the caterpillar can spawn, a set of error states if the caterpillar can not spawn
	 * @since 5.3.3
	 */
	Set<IErrorState> getCanSpawn(IButterflyNursery nursery, @Nullable IButterflyCocoon cocoon);


	/**
	 * @param playerKill Whether or not the butterfly was killed by a player.
	 * @param lootLevel  Loot level according to the weapon used to kill the butterfly.
	 * @return Array of itemstacks to drop on death of the given entity.
	 */
	NonNullList<ItemStack> getLootDrop(IEntityButterfly entity, boolean playerKill, int lootLevel);

	/**
	 * @param playerKill Whether or not the nursery was broken by a player.
	 * @param lootLevel  Fortune level.
	 * @return Array of itemstacks to drop on breaking of the nursery.
	 */
	NonNullList<ItemStack> getCaterpillarDrop(IButterflyNursery nursery, boolean playerKill, int lootLevel);

	/**
	 * @return itemstacks to drop on breaking of the cocoon.
	 */
	NonNullList<ItemStack> getCocoonDrop(IButterflyCocoon cocoon);

	/**
	 * Create an exact copy of this butterfly.
	 */
	@Override
	IButterfly copy();

}
