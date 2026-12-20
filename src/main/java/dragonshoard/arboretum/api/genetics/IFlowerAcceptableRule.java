package dragonshoard.arboretum.api.genetics;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface IFlowerAcceptableRule {

	/**
	 * Checks if the flower at this position is accepted by this rule.
	 * flowerType is passed in case this rule is registered for multiple flower types.
	 */
	boolean isAcceptableFlower(BlockState blockState, Level level, BlockPos pos, String flowerType);
}