package dragonshoard.arboretum.api.climate;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * This interface provides methods to add or remove {@link IClimateTransformer}s
 * and to get the current climate state at a given position.
 * <p>
 * You can use {@link IClimateRoot#getWorldClimate(Level)} to get the instance
 * of this interface that provides information about a given level.
 */
public interface IWorldClimateHolder {

	/**
	 * @return The cached climate state of the transformer at the given position.
	 */
	IClimateState getClimate(long position);

	/**
	 * @return The cached range of the transformer at the given position.
	 */
	int getRange(long position);

	/**
	 * @return The cached circular state of the transformer at the given position.
	 */
	boolean isCircular(long position);

	/**
	 * Adds the transformer to the chunk at the given chunk position.
	 */
	void addTransformer(long chunkPos, long transformerPos);

	/**
	 * Removes the transformer from the chunk at the given chunk position.
	 */
	void removeTransformer(long chunkPos, long transformerPos);

	/**
	 * Updates the cached climate state.
	 */
	void updateTransformer(IClimateTransformer transformer);

	/**
	 * Removes the transformer.
	 */
	void removeTransformer(IClimateTransformer transformer);

	/**
	 * @return The difference between the climate of the biome at the given position
	 * and the climate of the transformers within range of this location.
	 */
	IClimateState getState(BlockPos pos);

	/**
	 * @return The level game time when a transformer last changed its current state,
	 * or when a transformer was added to or removed from the holder.
	 */
	long getLastUpdate(BlockPos pos);

	/**
	 * @return The time of the last update of the chunk at the given position.
	 */
	long getLastUpdate(long chunkPos);

	/**
	 * @return Whether the given position is within range of the transformer
	 * at the specified position.
	 */
	boolean isPositionInTransformerRange(long position, Position2D blockPos);

	/**
	 * @return Whether the chunk at the given position has any transformers.
	 */
	boolean hasTransformers(BlockPos pos);
}