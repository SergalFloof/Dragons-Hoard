
package dragonshoard.forestry.core.network.packets;

import java.io.IOException;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.IStreamableGui;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;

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
