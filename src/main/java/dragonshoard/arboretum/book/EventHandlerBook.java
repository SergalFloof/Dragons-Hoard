package dragonshoard.arboretum.book;

import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.items.ItemHandlerHelper;

public class EventHandlerBook {

    private static final String HAS_BOOK = "dragonshoard.arboretum.spawned_book";

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!Config.spawnWithBook) {
            return;
        }

        Player player = event.getEntity();

        var data = player.getPersistentData();

        if (!data.getBoolean(HAS_BOOK)) {
            ItemHandlerHelper.giveItemToPlayer(
                    player,
                    new ItemStack(ItemRegistration.BOOK_FORESTER.get())
            );

            data.putBoolean(HAS_BOOK, true);
        }
    }
}