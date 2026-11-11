
package dragonshoard.forestry.apiculture.network.packets;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;

import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.apiculture.IBeekeepingLogic;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketHandlerServer;
import dragonshoard.forestry.core.network.IForestryPacketServer;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdServer;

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
