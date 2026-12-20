package dragonshoard.arboretum.core.network.packets;

import dragonshoard.arboretum.core.gui.IGuiSelectable;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerServer;
import dragonshoard.arboretum.core.network.IForestryPacketServer;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class PacketGuiSelectRequest extends ForestryPacket implements IForestryPacketServer {
    private final int primaryIndex;
    private final int secondaryIndex;

    public PacketGuiSelectRequest(int primaryIndex, int secondaryIndex) {
        this.primaryIndex = primaryIndex;
        this.secondaryIndex = secondaryIndex;
    }

    @Override
    public PacketIdServer getPacketId() {
        return PacketIdServer.GUI_SELECTION_REQUEST;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeVarInt(primaryIndex);
        data.writeVarInt(secondaryIndex);
    }

    public static class Handler implements IForestryPacketHandlerServer {
        @Override
        public void onPacketData(PacketBufferForestry data, ServerPlayer player) {
            int primary = data.readVarInt();
            int secondary = data.readVarInt();

            AbstractContainerMenu container = player.containerMenu;
            if (container instanceof IGuiSelectable guiSelectable) {
                guiSelectable.handleSelectionRequest(player, primary, secondary);
            }
        }
    }
}