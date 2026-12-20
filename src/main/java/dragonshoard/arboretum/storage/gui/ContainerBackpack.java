package dragonshoard.arboretum.storage.gui;

import dragonshoard.arboretum.core.gui.ContainerItemInventory;
import dragonshoard.arboretum.core.gui.slots.SlotFilteredInventory;
import dragonshoard.arboretum.registration.MenuRegistry;
import dragonshoard.arboretum.storage.inventory.ItemInventoryBackpack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.minecraft.world.inventory.MenuType;

public class ContainerBackpack extends ContainerItemInventory<ItemInventoryBackpack> {

    public enum Size {
        DEFAULT(3, 5, 44, 19),
        T2(5, 9, 8, 8);

        final int rows;
        final int columns;
        final int startX;
        final int startY;

        Size(int rows, int columns, int startX, int startY) {
            this.rows = rows;
            this.columns = columns;
            this.startX = startX;
            this.startY = startY;
        }

        public int getSize() {
            return rows * columns;
        }
    }

    public ContainerBackpack(Player player, Size size, ItemStack parent) {
        this(0, player, size, parent);
    }

    public ContainerBackpack(
            int containerId,
            Player player,
            Size size,
            ItemStack parent
    ) {
        super(
                MenuRegistry.BACKPACK.get(),
                containerId,
                new ItemInventoryBackpack(player, size.getSize(), parent),
                player.getInventory(),
                8,
                11 + size.startY + size.rows * 18
        );

        for (int row = 0; row < size.rows; row++) {
            for (int column = 0; column < size.columns; column++) {
                int slot = column + row * size.columns;

                addSlot(new SlotFilteredInventory(
                        inventory,
                        slot,
                        size.startX + column * 18,
                        size.startY + row * 18
                ));
            }
        }
    }
}