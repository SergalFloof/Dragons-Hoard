
package dragonshoard.forestry.core.network.packets;

import java.io.IOException;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;

import dragonshoard.forestry.api.climate.ClimateCapabilities;
import dragonshoard.forestry.api.climate.IClimateListener;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketHandlerServer;
import dragonshoard.forestry.core.network.IForestryPacketServer;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdServer;

public class PacketClimateListenerUpdateEntityRequest extends ForestryPacket implements IForestryPacketServer {

    private final Entity entity;

    public PacketClimateListenerUpdateEntityRequest(Entity entity) {
        this.entity = entity;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeEntityById(entity);
    }

    @Override
    public PacketIdServer getPacketId() {
        return PacketIdServer.CLIMATE_LISTENER_UPDATE_REQUEST_ENTITY;
    }

    public static class Handler implements IForestryPacketHandlerServer {

        @Override
        public void onPacketData(PacketBufferForestry data, ServerPlayer player) throws IOException {
            Entity entity = data.readEntityById(player.level());

            if (entity == null) {
                return;
            }

            IClimateListener listener = entity.getCapability(
                    ClimateCapabilities.CLIMATE_LISTENER
            ).resolve().orElse(null);

            if (listener != null) {
                listener.syncToClient(player);
            }
        }
    }
}
