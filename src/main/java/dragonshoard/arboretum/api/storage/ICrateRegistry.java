package dragonshoard.arboretum.api.storage;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Makes a new crate, registers it with the game registry,
 * and creates crating and uncrating recipes for the Carpenter.
 * The icon is rendered automatically from the contained item.
 * If an oreDictName is specified, it will make recipes using that.
 * <p>
 * Can only be called during the Init stage.
 */
public interface ICrateRegistry {

	void registerCrate(Item item);

	void registerCrate(Block block);

	void registerCrate(ItemStack stack);

	void registerCrate(String oreDictName);

	/**
	 * prevent a crate from being registered
	 *
	 * @param stack the ItemStack to blacklist
	 */
	default void blacklistCrate(ItemStack stack) {

	}

}
