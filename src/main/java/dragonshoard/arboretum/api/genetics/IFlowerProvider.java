package dragonshoard.arboretum.api.genetics;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface IFlowerProvider {

	boolean isAcceptedPollinatable(Level level, ICheckPollinatable pollinatable);

	/**
	 * @return The unique type used for the IFlowerRegistry.
	 * @since Forestry 4.0.0
	 */
	String getFlowerType();

	/**
	 * @return Short, human-readable identifier used in the beealyzer.
	 */
	String getDescription();

	/**
	 * Allows the flower provider to affect the produce at the given location.
	 * If this provider does not affect the products, it should return them unchanged.
	 *
	 * @return The modified or unmodified produce.
	 */
	NonNullList<ItemStack> affectProducts(
			Level level,
			IIndividual individual,
			BlockPos pos,
			NonNullList<ItemStack> products);
}