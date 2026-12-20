package dragonshoard.arboretum.api.farming;

import net.minecraft.core.BlockPos;

/**
 * Cache that can be used to store the last extents of {@link IFarmLogic}s.
 * Farm logic that performs many operations for a single position can use this
 * to cache the last position it worked on.
 */
public interface IExtentCache {

	/**
	 * Gets the current extent for the given direction and position.
	 */
	int getExtents(FarmDirection direction, BlockPos pos);

	/**
	 * Sets the current extent for the given direction and position.
	 */
	void setExtents(FarmDirection direction, BlockPos pos, int extent);

	/**
	 * Clears the cache for the given direction.
	 */
	void cleanExtents(FarmDirection direction);

	/**
	 * Gets the current extent, returning zero if it exceeds the maximum extent.
	 */
	default int getValidExtent(FarmDirection direction, BlockPos pos, int maxExtent) {
		int lastExtent = getExtents(direction, pos);
		if (lastExtent > maxExtent) {
			lastExtent = 0;
		}
		return lastExtent;
	}

	/**
	 * Offsets the base location by the valid extent in the given direction.
	 */
	default BlockPos getValidPosition(FarmDirection direction, BlockPos pos, int maxExtent,
			BlockPos baseLocation) {
		int extent = getValidExtent(direction, pos, maxExtent);
		return baseLocation.relative(direction.getFacing(), extent);
	}

	/**
	 * Increases the valid extent by one.
	 */
	default int increaseExtent(FarmDirection direction, BlockPos pos, int maxExtent) {
		int validExtent = getValidExtent(direction, pos, maxExtent);
		setExtents(direction, pos, ++validExtent);
		return validExtent;
	}
}