package dragonshoard.arboretum.api.storage;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.eventbus.api.Cancelable;

/**
 * Use {@code @SubscribeEvent} on a method taking this event as an argument.
 * Fires whenever a backpack attempts to store an item. Processing stops if
 * {@code stackToStow} becomes empty or the event is canceled.
 */
@Cancelable
public class BackpackStowEvent extends BackpackEvent {

    public final ItemStack stackToStow;

    public BackpackStowEvent(
            Player player,
            IBackpackDefinition backpackDefinition,
            Container backpackInventory,
            ItemStack stackToStow) {
        super(player, backpackDefinition, backpackInventory);
        this.stackToStow = stackToStow;
    }
}