package dragonshoard.arboretum.api.core;

import dragonshoard.arboretum.api.arboriculture.ArboricultureCapabilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Naturalist armor allows players to see pollinated tree leaves.
 *
 * @see ArboricultureCapabilities#ARMOR_NATURALIST
 */
public interface IArmorNaturalist {

	/**
	 * Called to determine whether this naturalist's armor allows the player
	 * to see pollinated tree leaves and flowers.
	 *
	 * @param player Player doing the viewing.
	 * @param armor  Armor item.
	 * @param doSee  Whether to actually perform the side effects of viewing.
	 * @return {@code true} if the armor allows the player to see pollination.
	 */
	boolean canSeePollination(Player player, ItemStack armor, boolean doSee);
}