package dragonshoard.arboretum.core.gui;

import net.minecraft.server.level.ServerPlayer;

public interface IGuiSelectable {
    /**
     * Handles a selection request from the client.
     */
    void handleSelectionRequest(ServerPlayer player, int primary, int secondary);
}