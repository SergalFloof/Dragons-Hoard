package dragonshoard.arboretum.api.genetics;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.core.IBlockPosPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

// See {@link dragonshoard.arboretum.api.apiculture.FlowerManager}.FlowerType___ for basic Forestry flower types.
// Each IFlowerProvider has one flower type, and multiple IFlowerProviders may share one type.
// "Acceptable flowers" allow nearby bees to do work.
// "Plantable flowers" are "Acceptable flowers" and are also planted randomly by bees.
public interface IFlowerRegistry {

	/**
	 * Register a new flower growth rule.
	 * This defines the flower planting logic for the specified flower types.
	 * Without a flower growth rule, no flowers of that type can be planted.
	 */
	void registerGrowthRule(IFlowerGrowthRule rule, String... flowerTypes);

	/**
	 * Registers an accepted flower with any state.
	 */
	void registerAcceptableFlower(Block block, String... flowerTypes);

	/**
	 * Registers an accepted flower with a particular state.
	 */
	void registerAcceptableFlower(BlockState blockState, String... flowerTypes);

	/**
	 * Registers custom logic for accepted flowers.
	 * These rules are inefficient compared to ones made with registerAcceptableFlower,
	 * but may be necessary for block-entity flowers.
	 * The flower types built into Forestry cannot be used here.
	 *
	 * @since Forestry 4.0.8
	 */
	void registerAcceptableFlowerRule(IFlowerAcceptableRule flowerAcceptableRule, String... flowerTypes);

	/**
	 * Registers a plantable flower.
	 * The distribution is based on its own weight and the total number of plants for this flowerType.
	 *
	 * @param weight Weight for the flower (Vanilla = 1.0, modded flowers < 1.0).
	 * @param flowerTypes See {@link dragonshoard.arboretum.api.apiculture.FlowerManager}.FlowerTypeXXX
	 */
	void registerPlantableFlower(BlockState blockState, double weight, String... flowerTypes);

	/**
	 * Calls the appropriate IFlowerGrowthRule to grow a flower at a specified position.
	 *
	 * @since Forestry 5.5.4
	 */
	boolean growFlower(
			String flowerType,
			Level level,
			IIndividual individual,
			BlockPos pos,
			Collection<BlockState> potentialFlowers);

	/**
	 * Gets an iterator over the area a bee can travel from its bee housing.
	 * Starts at the bee housing and spirals outward.
	 *
	 * @param beeHousing The bee housing that determines the area to check.
	 * @param bee The bee that determines the area to check.
	 * @return An iterator over the area a bee can travel from its bee housing.
	 * @since Forestry 5.5.2
	 */
	Iterator<BlockPos.MutableBlockPos> getAreaIterator(IBeeHousing beeHousing, IBee bee);

	/**
	 * Checks a single coordinate to see if it is an accepted flower.
	 *
	 * @since Forestry 5.5.2
	 */
	IBlockPosPredicate createAcceptedFlowerPredicate(String flowerType);

	/**
	 * Gets the coordinates of nearby accepted flowers, with size from 0 to maxFlowers.
	 *
	 * @param beeHousing The bee housing that determines the area to check.
	 * @param bee The bee that determines the area to check.
	 * @param flowerType See {@link dragonshoard.arboretum.api.apiculture.FlowerManager}.FlowerTypeXXX
	 * @param maxFlowers The largest number of flowers to check before returning. Use 1 if you only need 1.
	 * @deprecated Since Forestry 5.5.2. Use {@link #getAreaIterator(IBeeHousing, IBee)}
	 * and {@link #createAcceptedFlowerPredicate(String)}.
	 */
	@Deprecated
	List<BlockPos> getAcceptedFlowerCoordinates(
			IBeeHousing beeHousing,
			IBee bee,
			String flowerType,
			int maxFlowers);

	/**
	 * Checks a single coordinate to see if it is an accepted flower.
	 *
	 * @deprecated Since Forestry 5.5.2. Use {@link #createAcceptedFlowerPredicate(String)}.
	 */
	@Deprecated
	boolean isAcceptedFlower(String flowerType, Level level, BlockPos pos);

	/**
	 * Calls the appropriate IFlowerGrowthRule to grow a flower at a specified position.
	 *
	 * @deprecated Since Forestry 5.5.4. Use
	 * {@link #growFlower(String, Level, IIndividual, BlockPos, Collection)}.
	 */
	@Deprecated
	boolean growFlower(String flowerType, Level level, IIndividual individual, BlockPos pos);
}