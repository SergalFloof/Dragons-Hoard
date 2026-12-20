package dragonshoard.arboretum.core.items;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.circuits.ContainerSolderingIron;
import dragonshoard.arboretum.core.circuits.GuiSolderingIron;
import dragonshoard.arboretum.core.circuits.ISolderingIron;
import dragonshoard.arboretum.core.inventory.ItemInventorySolderingIron;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public class ItemSolderingIron extends ItemWithGui implements ISolderingIron {

    @Override
    @Nullable
    public Screen getGui(Player player, ItemStack heldItem, int data) {
        return new GuiSolderingIron(
                player,
                new ItemInventorySolderingIron(player, heldItem)
        );
    }

    @Override
    @Nullable
    public AbstractContainerMenu getContainer(
            Player player,
            ItemStack heldItem,
            int data
    ) {
        return getContainer(0, player, heldItem, data);
    }

    @Override
    @Nullable
    public AbstractContainerMenu getContainer(
            int containerId,
            Player player,
            ItemStack heldItem,
            int data
    ) {
        return new ContainerSolderingIron(
                MenuRegistry.SOLDERING_IRON.get(),
                containerId,
                player,
                new ItemInventorySolderingIron(player, heldItem)
        );
    }
}
