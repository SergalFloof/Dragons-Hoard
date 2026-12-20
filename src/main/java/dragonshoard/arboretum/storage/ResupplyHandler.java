
package dragonshoard.arboretum.storage;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.storage.BackpackResupplyEvent;
import dragonshoard.arboretum.core.IResupplyHandler;
import dragonshoard.arboretum.core.inventory.ItemInventory;
import dragonshoard.arboretum.storage.inventory.ItemInventoryBackpack;
import dragonshoard.arboretum.storage.items.ItemBackpack;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.common.MinecraftForge;

public class ResupplyHandler implements IResupplyHandler {

    private static List<ItemStack> getBackpacks(Inventory playerInventory) {
        List<ItemStack> backpacks = new ArrayList<>();

        for (ItemStack itemStack : playerInventory.items) {
            if (itemStack.getItem() instanceof ItemBackpack) {
                backpacks.add(itemStack);
            }
        }

        return backpacks;
    }

    @Override
    public void resupply(Player player) {

        // Do not resupply while another container is open.
        if (!(player.containerMenu instanceof InventoryMenu)) {
            return;
        }

        for (ItemStack backpack : getBackpacks(player.getInventory())) {
            if (ItemBackpack.getMode(backpack) != BackpackMode.RESUPPLY) {
                continue;
            }

            ItemBackpack backpackItem = (ItemBackpack) backpack.getItem();

            ItemInventory backpackInventory = new ItemInventoryBackpack(
                    player,
                    backpackItem.getBackpackSize(),
                    backpack
            );

            BackpackResupplyEvent event = new BackpackResupplyEvent(
                    player,
                    backpackItem.getDefinition(),
                    backpackInventory
            );

            if (!MinecraftForge.EVENT_BUS.post(event)) {
                for (int i = 0; i < backpackInventory.getContainerSize(); i++) {
                    ItemStack itemStack = backpackInventory.getItem(i);

                    if (topOffPlayerInventory(player, itemStack)) {
                        backpackInventory.setItem(i, itemStack);
                        backpackInventory.setChanged();
                        break;
                    }
                }
            }
        }
    }

    /**
     * Tops off an existing stack in the player's inventory by transferring
     * one item from the backpack.
     */
    private static boolean topOffPlayerInventory(Player player, ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return false;
        }

        Inventory playerInventory = player.getInventory();

        List<ItemStack> inventory = new ArrayList<>(
                playerInventory.items.size() + playerInventory.offhand.size()
        );

        inventory.addAll(playerInventory.items);
        inventory.addAll(playerInventory.offhand);

        for (ItemStack inventoryStack : inventory) {
            if (inventoryStack.isEmpty()
                    || inventoryStack.getCount() >= inventoryStack.getMaxStackSize()) {
                continue;
            }

            if (ItemStack.isSameItemSameTags(inventoryStack, itemStack)) {
                inventoryStack.grow(1);
                itemStack.shrink(1);
                playerInventory.setChanged();
                return true;
            }
        }

        return false;
    }
}
