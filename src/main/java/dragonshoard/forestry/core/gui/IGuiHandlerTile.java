
package dragonshoard.forestry.core.gui;

import javax.annotation.Nullable;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import dragonshoard.forestry.api.core.ILocatable;

public interface IGuiHandlerTile extends IGuiHandlerForestry, ILocatable {

    @Nullable
    AbstractContainerScreen<?> getGui(Player player, int data);

    @Nullable
    AbstractContainerMenu getContainer(Player player, int data);

    /** Creates the server menu with the container ID assigned by Minecraft. */
    @Nullable
    default AbstractContainerMenu getContainer(
            Player player,
            int containerId,
            int data
    ) {
        return getContainer(player, containerId);
    }
}
