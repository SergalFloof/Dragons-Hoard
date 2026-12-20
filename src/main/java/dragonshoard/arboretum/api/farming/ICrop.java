package dragonshoard.arboretum.api.farming;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

public interface ICrop {

	/**
	 * Harvests this crop, performing the necessary manipulations to set it
	 * into a harvested state.
	 *
	 * @return Products harvested, or {@code null} if this crop cannot be harvested.
	 */
	@Nullable
	NonNullList<ItemStack> harvest();

	BlockPos getPosition();
}