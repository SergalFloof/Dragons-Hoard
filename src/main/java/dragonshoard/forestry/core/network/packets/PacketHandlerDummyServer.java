
package dragonshoard.forestry.core.network.packets;

import java.io.IOException;

import net.minecraft.server.level.ServerPlayer;

import dragonshoard.forestry.core.network.IForestryPacketHandlerServer;
import dragonshoard.forestry.core.network.PacketBufferForestry;

public class PacketHandlerDummyServer extends PacketHandlerDummy implements IForestryPacketHandlerServer {

    public static final PacketHandlerDummyServer INSTANCE = new PacketHandlerDummyServer();

    private PacketHandlerDummyServer() {
    }

    @Override
    public void onPacketData(PacketBufferForestry data, ServerPlayer player) throws IOException {
        // Intentionally empty.
    }
}
