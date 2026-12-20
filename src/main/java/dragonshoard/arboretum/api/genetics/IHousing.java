package dragonshoard.arboretum.api.genetics;

import net.minecraft.core.BlockPos;

/**
 * Any housing, hatchery or nest with a location in the world.
 */
public interface IHousing {

	/**
	 * The coordinates of the housing.
	 */
	BlockPos getCoordinates();

}