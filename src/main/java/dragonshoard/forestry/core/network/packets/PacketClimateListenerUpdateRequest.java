
package dragonshoard.forestry.core.network.packets;

import java.io.IOException;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;

import dragonshoard.forestry.api.climate.ClimateCapabilities;
import dragonshoard.forestry.api.climate.IClimateListener;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketHandlerServer;
import dragonshoard.forestry.core.network.IForestryPacketServer;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdServer;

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
