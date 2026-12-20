package dragonshoard.arboretum.api.farming;

import net.minecraft.world.item.ItemStack;

/**
 * A simple version of the IFarmLogic.
 *
 * @apiNote TODO Remove this in 1.13
 */
public interface ISimpleFarmLogic {

	/**
	 * @return the itemStack that represents this farm logic. Used as an icon for the farm logic.
	 */
	ItemStack getIconItemStack();

	/**
	 * @deprecated Since 5.8
	 */
	@Deprecated
	Iterable<IFarmable> getSeeds();

	String getName();

}
