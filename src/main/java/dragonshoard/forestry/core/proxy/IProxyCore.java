
package dragonshoard.forestry.core.proxy;

import dragonshoard.forestry.core.AbstractMod;
import dragonshoard.forestry.core.modules.IModuleLifecycle;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Common proxy contract for Forestry module containers.
 *
 * Each module container owns its own proxy instance so registrations
 * and network operations retain the correct mod context.
 */

public interface IProxyCore extends IModuleLifecycle {

    void setMod(AbstractMod mod);

    Item registerItem(Item item);

    Block registerBlock(Block block);

    <B extends Block> void registerBlock(B block, BlockItem blockItem);

    void registerModels();

    void registerItemAndBlockColors();
}
