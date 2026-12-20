package dragonshoard.arboretum.core.gui;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;

/**
 * Interface for inventories that support multiple pages.
 */
public interface IPagedInventory extends Container {

    void flipPage(Player player, short page);
}