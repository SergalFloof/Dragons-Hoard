
package forestry.apiculture.network.packets;

import java.io.IOException;

import forestry.api.apiculture.IBeeHousing;
import forestry.api.apiculture.IBeekeepingLogic;
import forestry.apiculture.BeekeepingLogic;
import forestry.core.network.ForestryPacket;
import forestry.core.network.IForestryPacketClient;
import forestry.core.network.IForestryPacketHandlerClient;
import forestry.core.network.PacketBufferForestry;
import forestry.core.network.PacketIdClient;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class PacketBeeLogicActiveEntity extends ForestryPacket implements IForestryPacketClient {

    private final Entity entity;
    private final BeekeepingLogic beekeepingLogic;

    public PacketBeeLogicActiveEntity(IBeeHousing housing, Entity entity) {
        this.entity = entity;
        this.beekeepingLogic = (BeekeepingLogic) housing.getBeekeepingLogic();
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.BEE_LOGIC_ACTIVE_ENTITY;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeEntityById(entity);
        beekeepingLogic.writeData(data);
    }

    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) throws IOException {
            Entity entity = data.readEntityById(player.level());

            if (entity instanceof IBeeHousing beeHousing) {
                IBeekeepingLogic beekeepingLogic = beeHousing.getBeekeepingLogic();

                if (beekeepingLogic instanceof BeekeepingLogic) {
                    beekeepingLogic.readData(data);
                }
            }
        }
    }
}
