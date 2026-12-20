
package dragonshoard.arboretum.core.network.packets;

import java.io.IOException;

import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PacketHandlerDummyClient extends PacketHandlerDummy implements IForestryPacketHandlerClient {

    public static final PacketHandlerDummyClient INSTANCE = new PacketHandlerDummyClient();

    private PacketHandlerDummyClient() {
    }

    @Override
    public void onPacketData(PacketBufferForestry data, Player player) throws IOException {
        // Intentionally empty.
    }
}
