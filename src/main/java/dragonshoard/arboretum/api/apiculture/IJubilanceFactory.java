package dragonshoard.arboretum.api.apiculture;

import net.minecraft.world.level.block.state.BlockState;

public interface IJubilanceFactory {
	/**
	 * The default Jubilance Provider is satisfied when the humidity and temperature are ideal for the bee.
	 */
	IJubilanceProvider getDefault();

	/**
	 * The Requires Resource Jubilance Provider is satisfied when a specific block is under the hive.
	 */
	IJubilanceProvider getRequiresResource(BlockState... acceptedBlockStates);
}