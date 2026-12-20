package dragonshoard.arboretum.api.climate;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public interface IClimateRoot {

	/**
	 * @return The listener at the given position in the given level, if there is any.
	 */
	@Nullable
	IClimateListener getListener(Level level, BlockPos pos);

	/**
	 * Can be used to get the climate state without the use of an {@link IClimateListener}.
	 *
	 * @return The climate state at the given location.
	 */
	IClimateState getState(Level level, BlockPos pos);

	/**
	 * @return The climate of the biome at the given position contained in a {@link IClimateState}.
	 */
	IClimateState getBiomeState(Level level, BlockPos pos);

	/**
	 * @return Create a climate provider.
	 */
	IClimateProvider getDefaultClimate(Level level, BlockPos pos);

	/**
	 * @return The climate holder of the given level.
	 */
	IWorldClimateHolder getWorldClimate(Level level);
}