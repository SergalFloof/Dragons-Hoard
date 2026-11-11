
package forestry.core.network.packets;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import forestry.api.core.IErrorLogic;
import forestry.api.core.IErrorLogicSource;
import forestry.core.network.ForestryPacket;
import forestry.core.network.IForestryPacketClient;
import forestry.core.network.IForestryPacketHandlerClient;
import forestry.core.network.PacketBufferForestry;
import forestry.core.network.PacketIdClient;

public class PacketErrorUpdateEntity extends ForestryPacket
        implements IForestryPacketClient {

    private final Entity entity;
    private final IErrorLogic errorLogic;

    public PacketErrorUpdateEntity(
            Entity entity,
            IErrorLogicSource errorLogicSource
    ) {
        this.entity = entity;
        this.errorLogic = errorLogicSource.getErrorLogic();
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.ERROR_UPDATE_ENTITY;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeEntityById(entity);
        errorLogic.writeData(data);
    }

    @OnlyIn(Dist.CLIENT)
    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) {
            Entity entity = data.readEntityById(player.level());

            if (entity instanceof IErrorLogicSource errorSource) {
                IErrorLogic errorLogic = errorSource.getErrorLogic();
                errorLogic.readData(data);
            }
        }
    }
}
