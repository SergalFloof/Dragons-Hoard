
package dragonshoard.arboretum.core.proxy;

import dragonshoard.arboretum.core.modules.IModuleLifecycle;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Common proxy contract for Forestry module containers.
 *
 * Each module container owns its own proxy instance for
 * side-specific functionality and registrations.
 */

public interface IProxyCore extends IModuleLifecycle {

    Item registerItem(Item item);

    Block registerBlock(Block block);

    <B extends Block> void registerBlock(B block, BlockItem blockItem);

    void registerModels();

    void registerItemAndBlockColors();
}
