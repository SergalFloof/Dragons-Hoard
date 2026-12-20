package dragonshoard.arboretum.apiculture.items;

import dragonshoard.arboretum.apiculture.gui.ContainerImprinter;
import dragonshoard.arboretum.apiculture.gui.GuiImprinter;
import dragonshoard.arboretum.apiculture.inventory.ItemInventoryImprinter;
import dragonshoard.arboretum.core.items.ItemWithGui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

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