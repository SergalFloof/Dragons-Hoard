
package dragonshoard.arboretum.apiculture.network.packets;

import net.minecraft.world.entity.Entity;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IBeekeepingLogic;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerServer;
import dragonshoard.arboretum.core.network.IForestryPacketServer;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdServer;
import net.minecraft.server.level.ServerPlayer;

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
