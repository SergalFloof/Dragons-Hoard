package dragonshoard.arboretum.api.genetics;

import java.util.Collection;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface IFlowerGrowthHelper {

	/**
	 * Plants a random flower from flowerType at the specified position.
	 *
	 * @return {@code true} if successful, {@code false} if it could not be planted.
	 * @deprecated Use {@link #plantRandomFlower(String, Level, BlockPos, Collection)} instead.
	 */
	@Deprecated
	boolean plantRandomFlower(String flowerType, Level level, BlockPos pos);

	/**
	 * Plants a random flower from flowerType at the specified position.
	 *
	 * @param flowerType       the flower type that can be planted
	 * @param level            the level in which to plant flowers
	 * @param pos              the position to plant the flowers
	 * @param potentialFlowers the potential flowers that can be planted
	 * @return {@code true} if a flower was planted, {@code false} otherwise
	 * @since Forestry 5.5.4
	 */
	boolean plantRandomFlower(String flowerType, Level level, BlockPos pos,
			Collection<BlockState> potentialFlowers);
}