
package dragonshoard.arboretum.storage;

import dragonshoard.arboretum.api.storage.IBackpackDefinition;
import dragonshoard.arboretum.core.IPickupHandler;
import dragonshoard.arboretum.storage.gui.ContainerBackpack;
import dragonshoard.arboretum.storage.gui.ContainerNaturalistBackpack;
import dragonshoard.arboretum.storage.items.ItemBackpack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class PickupHandlerStorage implements IPickupHandler {

    @Override
    public boolean onItemPickup(Player player, ItemEntity entityItem) {
        ItemStack itemStack = entityItem.getItem();

        if (itemStack.isEmpty()) {
            return false;
        }

        // Do not pick up items while a backpack is open.
        if (player.containerMenu instanceof ContainerBackpack
                || player.containerMenu instanceof ContainerNaturalistBackpack) {
            return false;
        }

        // Top off existing stacks in the player's inventory first.
        topOffPlayerInventory(player, itemStack);

        for (ItemStack pack : player.getInventory().items) {
            if (itemStack.isEmpty()) {
                break;
            }

            if (pack.isEmpty() || !(pack.getItem() instanceof ItemBackpack backpack)) {
                continue;
            }

            IBackpackDefinition backpackDefinition = backpack.getDefinition();

            if (backpackDefinition.getFilter().test(itemStack)) {
                ItemBackpack.tryStowing(player, pack, itemStack);
            }
        }

        return itemStack.isEmpty();
    }

    /**
     * Tops off existing stacks in the player's inventory. This allows
     * partially filled stacks to be replenished by picked-up items.
     */
    private static void topOffPlayerInventory(Player player, ItemStack itemStack) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack inventoryStack = player.getInventory().getItem(i);

            // Only add to existing stacks.
            if (inventoryStack.isEmpty()) {
                continue;
            }

            if (inventoryStack.getCount() >= inventoryStack.getMaxStackSize()) {
                continue;
            }

            if (ItemStack.isSameItemSameTags(inventoryStack, itemStack)) {
                int space = inventoryStack.getMaxStackSize()
                        - inventoryStack.getCount();

                int amountToAdd = Math.min(space, itemStack.getCount());

                inventoryStack.grow(amountToAdd);
                itemStack.shrink(amountToAdd);
            }

            if (itemStack.isEmpty()) {
                return;
            }
        }
    }
}
