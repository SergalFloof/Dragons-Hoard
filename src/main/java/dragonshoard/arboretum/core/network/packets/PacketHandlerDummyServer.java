
package dragonshoard.arboretum.core.network.packets;

import java.io.IOException;

import dragonshoard.arboretum.core.network.IForestryPacketHandlerServer;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import net.minecraft.server.level.ServerPlayer;

public class PacketHandlerDummyServer extends PacketHandlerDummy implements IForestryPacketHandlerServer {

    public static final PacketHandlerDummyServer INSTANCE = new PacketHandlerDummyServer();

    private PacketHandlerDummyServer() {
    }

    @Override
    public void onPacketData(PacketBufferForestry data, ServerPlayer player) throws IOException {
        // Intentionally empty.
    }
}
