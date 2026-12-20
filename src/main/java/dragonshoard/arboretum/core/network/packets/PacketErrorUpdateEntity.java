
package dragonshoard.arboretum.core.network.packets;

import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.core.IErrorLogicSource;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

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
