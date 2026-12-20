
package dragonshoard.arboretum.core;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

public interface IPickupHandler {

    /**
     * Returns true if the item was picked up completely.
     */
    boolean onItemPickup(Player player, ItemEntity item);
}
