package forestry.core.network.packets;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

import forestry.core.gui.IGuiSelectable;
import forestry.core.network.ForestryPacket;
import forestry.core.network.IForestryPacketHandlerServer;
import forestry.core.network.IForestryPacketServer;
import forestry.core.network.PacketBufferForestry;
import forestry.core.network.PacketIdServer;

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