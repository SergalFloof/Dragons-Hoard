package dragonshoard.forestry.apiculture.items;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.apiculture.gui.ContainerImprinter;
import dragonshoard.forestry.apiculture.gui.GuiImprinter;
import dragonshoard.forestry.apiculture.inventory.ItemInventoryImprinter;
import dragonshoard.forestry.core.items.ItemWithGui;

public class ItemImprinter extends ItemWithGui {

    public ItemImprinter() {
        super();
    }

    @Override
    public Screen getGui(Player player, ItemStack heldItem, int data) {
        return new GuiImprinter(
                player.getInventory(),
                new ItemInventoryImprinter(player, heldItem)
        );
    }

    @Override
    public AbstractContainerMenu getContainer(
            Player player,
            ItemStack heldItem,
            int data
    ) {
        return new ContainerImprinter(
                player.getInventory(),
                new ItemInventoryImprinter(player, heldItem)
        );
    }
}