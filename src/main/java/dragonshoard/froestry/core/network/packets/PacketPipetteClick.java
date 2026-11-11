package forestry.core.network.packets;

import net.minecraft.server.level.ServerPlayer;

import forestry.core.gui.IContainerLiquidTanks;
import forestry.core.network.ForestryPacket;
import forestry.core.network.IForestryPacketHandlerServer;
import forestry.core.network.IForestryPacketServer;
import forestry.core.network.PacketBufferForestry;
import forestry.core.network.PacketIdServer;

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