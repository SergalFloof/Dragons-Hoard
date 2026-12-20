package dragonshoard.arboretum.api.farming;

import java.util.Collection;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

/**
 * Easily extendable default farm listener.
 * By itself, this farm listener does nothing.
 * Farm listeners should inherit from this class unless they need to listen for everything.
 */
public class DefaultFarmListener implements IFarmListener {

	@Override
	public boolean beforeCropHarvest(ICrop crop) {
		return false;
	}

	@Override
	public void afterCropHarvest(NonNullList<ItemStack> harvested, ICrop crop) {
	}

	@Override
	public void hasCollected(NonNullList<ItemStack> collected, IFarmLogic logic) {
	}

	@Override
	public void hasCultivated(IFarmLogic logic, BlockPos pos, FarmDirection direction, int extent) {
	}

	@Override
	public void hasScheduledHarvest(Collection<ICrop> harvested, IFarmLogic logic, BlockPos pos,
			FarmDirection direction, int extent) {
	}

	@Override
	public boolean cancelTask(IFarmLogic logic, FarmDirection direction) {
		return false;
	}
}