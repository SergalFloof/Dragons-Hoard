package dragonshoard.arboretum.core.gui;

import javax.annotation.Nullable;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public interface IGuiHandlerItem extends IGuiHandlerForestry {

    @Nullable
    Screen getGui(Player player, ItemStack heldItem, int data);

    @Nullable
    AbstractContainerMenu getContainer(Player player, ItemStack heldItem, int data);

    @Nullable
    default AbstractContainerMenu getContainer(
            int containerId,
            Player player,
            ItemStack heldItem,
            int data
    ) {
        return getContainer(player, heldItem, data);
    }
}
