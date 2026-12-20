
package dragonshoard.arboretum.core.network.packets;

import java.io.IOException;

import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.IStreamableGui;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class PacketGuiUpdateEntity extends ForestryPacket implements IForestryPacketClient {

    private final Entity entity;
    private final IStreamableGui streamableGui;

    public PacketGuiUpdateEntity(IStreamableGui streamableGui, Entity entity) {
        this.entity = entity;
        this.streamableGui = streamableGui;
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.GUI_UPDATE_ENTITY;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeEntityById(entity);
        streamableGui.writeGuiData(data);
    }

    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) throws IOException {
            Entity entity = data.readEntityById(player.level());

            if (entity instanceof IStreamableGui streamableGui) {
                streamableGui.readGuiData(data);
            }
        }
    }
}
