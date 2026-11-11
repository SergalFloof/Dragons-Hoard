
package forestry.apiculture.network.packets;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;

import forestry.api.apiculture.IBeeHousing;
import forestry.api.apiculture.IBeekeepingLogic;
import forestry.core.network.ForestryPacket;
import forestry.core.network.IForestryPacketHandlerServer;
import forestry.core.network.IForestryPacketServer;
import forestry.core.network.PacketBufferForestry;
import forestry.core.network.PacketIdServer;

public class PacketBeeLogicEntityRequest extends ForestryPacket implements IForestryPacketServer {

    private final Entity entity;

    public PacketBeeLogicEntityRequest(Entity entity) {
        this.entity = entity;
    }

    @Override
    public PacketIdServer getPacketId() {
        return PacketIdServer.BEE_LOGIC_ACTIVE_ENTITY_REQUEST;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeEntityById(entity);
    }

    public static class Handler implements IForestryPacketHandlerServer {

        @Override
        public void onPacketData(PacketBufferForestry data, ServerPlayer player) {
            Entity entity = data.readEntityById(player.serverLevel());

            if (entity instanceof IBeeHousing beeHousing) {
                IBeekeepingLogic beekeepingLogic = beeHousing.getBeekeepingLogic();
                beekeepingLogic.syncToClient(player);
            }
        }
    }
}
