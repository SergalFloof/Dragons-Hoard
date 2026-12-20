
package dragonshoard.arboretum.core.network.packets;

import java.io.IOException;

import dragonshoard.arboretum.api.climate.ClimateCapabilities;
import dragonshoard.arboretum.api.climate.IClimateListener;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerServer;
import dragonshoard.arboretum.core.network.IForestryPacketServer;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdServer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;

public class PacketClimateListenerUpdateRequest extends ForestryPacket implements IForestryPacketServer {

    private final BlockPos pos;

    public PacketClimateListenerUpdateRequest(BlockPos pos) {
        this.pos = pos;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
    }

    @Override
    public PacketIdServer getPacketId() {
        return PacketIdServer.CLIMATE_LISTENER_UPDATE_REQUEST;
    }

    public static class Handler implements IForestryPacketHandlerServer {

        @Override
        public void onPacketData(PacketBufferForestry data, ServerPlayer player) throws IOException {
            BlockPos pos = data.readBlockPos();
            BlockEntity blockEntity = player.level().getBlockEntity(pos);

            if (blockEntity == null) {
                return;
            }

            IClimateListener listener = blockEntity.getCapability(
                    ClimateCapabilities.CLIMATE_LISTENER
            ).resolve().orElse(null);

            if (listener != null) {
                listener.syncToClient(player);
            }
        }
    }
}
