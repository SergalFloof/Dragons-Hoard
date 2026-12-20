package dragonshoard.arboretum.api.storage;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.eventbus.api.Cancelable;

/**
 * Use {@code @SubscribeEvent} on a method taking this event as an argument.
 * Fires whenever a backpack attempts to resupply a player's inventory.
 * Processing stops if the event is canceled.
 */
@Cancelable
public class BackpackResupplyEvent extends BackpackEvent {

    public BackpackResupplyEvent(
            Player player,
            IBackpackDefinition backpackDefinition,
            Container backpackInventory) {
        super(player, backpackDefinition, backpackInventory);
    }
}