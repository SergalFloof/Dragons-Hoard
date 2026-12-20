package dragonshoard.arboretum.api.genetics;

import java.util.Collection;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Basic condition for flower growing, such as checking that the soil is the correct type.
 */
public interface IFlowerGrowthRule {

	/**
	 * Checks a position for suitability, and then plants a flower there.
	 * Returns {@code true} on success.
	 * Implementations can plant a random flower using {@link IFlowerGrowthHelper#plantRandomFlower}.
	 *
	 * @since Forestry 4.0.8
	 * @deprecated Use {@link #growFlower(IFlowerGrowthHelper, String, Level, BlockPos, Collection)} instead.
	 */
	@Deprecated
	boolean growFlower(IFlowerGrowthHelper helper, String flowerType, Level level, BlockPos pos);

	/**
	 * Checks a position for suitability, and then plants a flower there.
	 * Returns {@code true} on success.
	 * Implementations can plant a random flower using {@link IFlowerGrowthHelper#plantRandomFlower}.
	 *
	 * @since Forestry 5.5.4
	 */
	default boolean growFlower(IFlowerGrowthHelper helper, String flowerType, Level level, BlockPos pos,
			Collection<BlockState> potentialFlowers) {
		//noinspection deprecation
		return growFlower(helper, flowerType, level, pos);
	}
}