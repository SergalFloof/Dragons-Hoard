package dragonshoard.arboretum.core.network.packets;

import dragonshoard.arboretum.core.gui.IContainerLiquidTanks;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerServer;
import dragonshoard.arboretum.core.network.IForestryPacketServer;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdServer;
import net.minecraft.server.level.ServerPlayer;

public class PacketPipetteClick extends ForestryPacket
        implements IForestryPacketServer {

    private final int slot;

    public PacketPipetteClick(int slot) {
        this.slot = slot;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeVarInt(slot);
    }

    @Override
    public PacketIdServer getPacketId() {
        return PacketIdServer.PIPETTE_CLICK;
    }

    public static class Handler implements IForestryPacketHandlerServer {

        @Override
        public void onPacketData(PacketBufferForestry data, ServerPlayer player) {
            int slot = data.readVarInt();

            if (player.containerMenu instanceof IContainerLiquidTanks container) {
                container.handlePipetteClick(slot, player);
            }
        }
    }
}