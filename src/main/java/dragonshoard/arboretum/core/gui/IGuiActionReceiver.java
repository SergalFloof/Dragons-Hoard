
package dragonshoard.arboretum.core.gui;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * Receives GUI actions sent from a client to the server.
 */
public interface IGuiActionReceiver {
    void receiveGuiAction(Player player, CompoundTag action);
}
