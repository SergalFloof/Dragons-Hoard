package dragonshoard.arboretum.api.apiculture;

import net.minecraft.world.item.ItemStack;

public interface IHiveFrame {

	/**
	 * Wears out a frame.
	 *
	 * @param housing IBeeHousing the frame is contained in.
	 * @param frame   ItemStack containing the actual frame.
	 * @param queen   Current queen in the caller.
	 * @param wear    Integer denoting the amount worn out. The wear modifier of the current beekeeping mode has already been taken into account.
	 * @return ItemStack containing the actual frame with adjusted damage, or Empty ItemStack if it has been broken.
	 */
	ItemStack frameUsed(IBeeHousing housing, ItemStack frame, IBee queen, int wear);

	/**
	 * @param frame ItemStack containing the actual frame.
	 * @return the {@link IBeeModifier} for this frame.
	 * @since Forestry 5.5.1
	 */
	default IBeeModifier getBeeModifier(ItemStack frame) {
		return getBeeModifier();
	}

	/**
	 * @deprecated since Forestry 5.5.1. Use {@link #getBeeModifier(ItemStack)}
	 */
	@Deprecated
	IBeeModifier getBeeModifier();
}
