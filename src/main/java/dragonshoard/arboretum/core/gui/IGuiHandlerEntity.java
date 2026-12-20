package dragonshoard.arboretum.core.gui;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

public interface IGuiHandlerEntity extends IGuiHandlerForestry {

    AbstractContainerScreen<?> getGui(Player player, int data);

    AbstractContainerMenu getContainer(Player player, int data);

    // Can't be named getEntityId() for obfuscation reasons.
    int getIdOfEntity();
}
